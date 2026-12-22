package net.liukrast.carver.client.model;

import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.liukrast.carver.world.item.SnowGearItem;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class SkiAnimation {
    public static boolean renderingFirstPersonHand;

    public static boolean hidesHeldItems(Player player) {
        return SkiPhysics.state(player).isMoving() && !player.isUsingItem();
    }

    public static final float CARRY_ARM_PITCH = -0.95f;
    public static final float TUCK_POLE_PITCH = -0.3f;
    public static final float SKI_CAPE_MAX_ANGLE = 25f;
    private static final float LAYER_POSE_EPSILON = 1e-5f;
    private static final Matrix4f LAYER_POSE = new Matrix4f();

    @Nullable
    public static HumanoidArm carryArm(Player player) {
        if(SkiPhysics.state(player).isActive()) return null;
        if(player.getMainHandItem().getItem() instanceof SnowGearItem) return player.getMainArm();
        if(player.getOffhandItem().getItem() instanceof SnowGearItem) return player.getMainArm().getOpposite();
        return null;
    }

    @Nullable
    private static SnowGearModel flyingGear(Player player) {
        if(!player.getAbilities().flying || SkiPhysics.state(player).isActive()) return null;
        return SnowGearModels.get(player.getItemBySlot(EquipmentSlot.FEET));
    }

    public static boolean flyingPose(PlayerModel<?> m, Player player) {
        SnowGearModel gear = flyingGear(player);
        if(gear == null) return false;
        gear.poseFlying(m);
        return true;
    }

    public static boolean posesPlayer(Player player) {
        return SkiPhysics.state(player).isActive() || flyingGear(player) != null || carryArm(player) != null;
    }

    public static void carryPose(HumanoidModel<?> m, Player player) {
        HumanoidArm side = carryArm(player);
        if(side == null) return;
        if(m.attackTime > 0 && player.swingingArm != null
                && (player.swingingArm == InteractionHand.MAIN_HAND) == (side == player.getMainArm())) return;
        ModelPart arm = side == HumanoidArm.RIGHT ? m.rightArm : m.leftArm;
        float s = side == HumanoidArm.RIGHT ? 1 : -1;
        arm.xRot = CARRY_ARM_PITCH + (m.crouching ? 0.4f : 0);
        arm.yRot = -0.1f * s;
        arm.zRot = 0.05f * s;
    }

    public static void captureLayerPose(PoseStack poseStack, LivingEntity entity) {
        if(entity instanceof Player player && SkiPhysics.state(player).isActive()) LAYER_POSE.set(poseStack.last().pose());
    }

    public static void followBody(PoseStack poseStack, EntityModel<?> model, LivingEntity entity) {
        if(!(model instanceof PlayerModel<?> pm) || !(entity instanceof Player player) || !SkiPhysics.state(player).isActive()) return;
        if(poseStack.last().pose().equals(LAYER_POSE, LAYER_POSE_EPSILON)) pm.body.translateAndRotate(poseStack);
    }

    public static float poleTilt(ModelPart arm, Player player, float partialTick) {
        float w = SkiPhysics.state(player).getTuckAnim(partialTick);
        if(w <= 0) return 0;
        return w * (TUCK_POLE_PITCH - arm.xRot);
    }

    public static float capeAngle(float angle, Player player) {
        if(!SkiPhysics.state(player).isActive()) return angle;
        if(player.isCrouching()) angle -= 25;
        return Mth.clamp(angle, 6, SKI_CAPE_MAX_ANGLE);
    }

    public static void resetPose(HumanoidModel<?> m) {
        m.head.resetPose();
        m.body.resetPose();
        m.rightArm.resetPose();
        m.leftArm.resetPose();
        m.rightLeg.resetPose();
        m.leftLeg.resetPose();
    }

    public static void setupAnim(PlayerModel<?> m, Player player, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        SnowGearModel gear = SnowGearModels.get(player.getItemBySlot(EquipmentSlot.FEET));
        if(gear == null) return;
        SkiState state = SkiPhysics.state(player);
        float partialTick = Mth.clamp(ageInTicks - player.tickCount, 0, 1);
        float ground = 1 - state.getAirAnim(partialTick);
        float curve = ground * Mth.clamp(state.getTurnAnim(partialTick) + slopeCurve(state, partialTick), -1, 1);
        gear.poseRider(m, state, partialTick, curve);
        m.hat.copyFrom(m.head);
    }

    private static float slopeCurve(SkiState state, float partialTick) {
        float amount = CarverClientConfig.SLOPE_LEAN.get().floatValue();
        if(amount <= 0) return 0;
        Vec3 normal = state.getNormal(partialTick);
        float yaw = state.getHeading(partialTick) * Mth.DEG_TO_RAD;
        double side = -normal.x * Mth.cos(yaw) - normal.z * Mth.sin(yaw);
        float roll = (float) Math.asin(Mth.clamp(side, -1, 1));
        return -roll / (Mth.PI / 4) * amount;
    }

}
