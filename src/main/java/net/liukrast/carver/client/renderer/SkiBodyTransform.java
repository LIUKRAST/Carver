package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.physics.SkiState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SkiBodyTransform {
    private static final float MODEL_SCALE = 0.9375f;
    private static final float MODEL_OFFSET = 1.501f;
    public static final float TRICK_PIVOT = 0.9f;

    private SkiBodyTransform() {}

    public static void apply(PoseStack poseStack, SkiState state, float partialTick) {
        poseStack.translate(0, state.getVisualOffset(partialTick) + state.getRenderLift(partialTick), 0);

        var up = new Vector3f(0, 1, 0);
        var normal = state.getNormal(partialTick).toVector3f();
        var tilt = up.lerp(normal, CarverClientConfig.SLOPE_ALIGNMENT.get().floatValue(), new Vector3f()).normalize();
        poseStack.mulPose(new Quaternionf().rotationTo(up, tilt));

        float maxLean = CarverClientConfig.MAX_LEAN_ANGLE.get().floatValue();
        float lean = Mth.clamp(state.getLean(partialTick) * CarverClientConfig.LEAN_MULTIPLIER.get().floatValue(), -maxLean, maxLean);
        float yaw = state.getHeading(partialTick) * Mth.DEG_TO_RAD;
        poseStack.mulPose(new Quaternionf().rotationAxis(lean * Mth.DEG_TO_RAD, -Mth.sin(yaw), 0, Mth.cos(yaw)));

        float flip = state.getFlip(partialTick);
        float spin = state.getSpin(partialTick);
        if(flip == 0 && spin == 0) return;
        poseStack.translate(0, TRICK_PIVOT, 0);
        poseStack.mulPose(trickRotation(flip, spin, yaw));
        poseStack.translate(0, -TRICK_PIVOT, 0);
    }

    public static Quaternionf trickRotation(float flip, float spin, float yaw) {
        return Axis.YP.rotationDegrees(-spin).mul(new Quaternionf().rotationAxis(-flip * Mth.DEG_TO_RAD, -Mth.cos(yaw), 0, -Mth.sin(yaw)));
    }

    public static void applyModel(PoseStack poseStack, Player player, float bodyRot) {
        float scale = player.getScale();
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - bodyRot));
        poseStack.scale(-MODEL_SCALE, -MODEL_SCALE, MODEL_SCALE);
        poseStack.translate(0, -MODEL_OFFSET, 0);
    }

    public static void applyModelAtEyes(PoseStack poseStack, float yaw, float tilt) {
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        poseStack.scale(-MODEL_SCALE, -MODEL_SCALE, MODEL_SCALE);
        poseStack.mulPose(Axis.XP.rotationDegrees(-tilt));
        poseStack.translate(0, Player.DEFAULT_EYE_HEIGHT / MODEL_SCALE - MODEL_OFFSET, 0);
    }

    public static void applySki(PoseStack poseStack, ModelPart leg, boolean flat) {
        leg.translateAndRotate(poseStack);
        poseStack.translate(0, 12/16f, 0);
        if(flat && leg.xRot != 0) poseStack.mulPose(Axis.XP.rotation(-leg.xRot));
        poseStack.translate(0, 1/16f, 12/16f);
    }
}
