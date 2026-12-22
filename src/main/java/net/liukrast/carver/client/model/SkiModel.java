package net.liukrast.carver.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.liukrast.carver.CarverConfig;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.client.renderer.SkiBodyTransform;
import net.liukrast.carver.client.renderer.SkiPatternRenderer;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiState;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SkiModel extends Model implements SnowGearModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(CarverConstants.id("ski"), "main");
    public static final ModelLayerLocation PATTERN_LAYER = new ModelLayerLocation(CarverConstants.id("ski"), "pattern");
    public static final ResourceLocation TEXTURE = CarverConstants.id("textures/entity/ski.png");

    private final ModelPart ski;
    private final ModelPart pole;
    @Nullable
    private SkiPatternRenderer<SkiModel> patterns;

    public SkiModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.ski = root.getChild("ski");
        this.pole = root.getChild("pole");
    }

    public static final int PATTERN_TEXTURE_WIDTH = 32;
    public static final int PATTERN_TEXTURE_HEIGHT = 32;

    public static LayerDefinition createBodyLayer() {
        return LayerDefinition.create(createMesh(), 32, 32);
    }

    public static LayerDefinition createPatternLayer() {
        return LayerDefinition.create(createMesh(), PATTERN_TEXTURE_WIDTH, PATTERN_TEXTURE_HEIGHT);
    }

    private static MeshDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(
                "ski",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2, -28, -1, 4, 28, 1)
                        .texOffs(19, 0).addBox(-1, -15, -2, 2, 6, 1)
                        .texOffs(0, 30).addBox(-2, -28, -2, 4, 1, 1),
                PartPose.offsetAndRotation(0, 0, 0, -Mth.HALF_PI, Mth.PI, 0)
        );

        root.addOrReplaceChild(
                "pole",
                CubeListBuilder.create()
                        .texOffs(10, 0).addBox(0, -22, -1, 1, 22, 1)
                        .texOffs(14, 0).addBox(0, -22, -1, 1, 22, 1, new CubeDeformation(0.2f))
                        .texOffs(5, 27).addBox(-2, -1, -3, 5, 0, 5),
                PartPose.offsetAndRotation(0, 0, 15, Mth.HALF_PI, 0, 0)
        );

        return mesh;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        ski.render(poseStack, buffer, packedLight, packedOverlay, color);
        pole.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public void renderSkiOnly(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        ski.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public void renderPoleOnly(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        pole.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public void renderPoleInHand(PoseStack poseStack, VertexConsumer buffer, int packedLight, boolean rightArm, float tilt) {
        renderPoleInHand(poseStack, buffer, packedLight, rightArm, tilt, -1);
    }

    public void renderPoleInHand(PoseStack poseStack, VertexConsumer buffer, int packedLight, boolean rightArm, float tilt, int color) {
        poseStack.pushPose();
        poseStack.translate(0, 8/16f, 0);
        if(tilt != 0) poseStack.mulPose(Axis.XP.rotation(tilt));
        poseStack.translate(rightArm ? 0.001f : -1.001f/16f, 0, 3/16f);
        pole.render(poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, color);
        poseStack.popPose();
    }

    public static final float TUCK_LEG_PITCH = 0.5f;

    public SkiModel withPatterns(SkiPatternRenderer<SkiModel> patterns) {
        this.patterns = patterns;
        return this;
    }

    private static final float CARRY_SHOULDER_X = 6f;
    private static final float CARRY_HEIGHT = -2.5f;
    private static final float CARRY_PITCH = 40f;
    private static final float CARRY_YAW = 6f;
    private static final float CARRY_CONTACT = 11f;

    @Override
    public float carriedTilt() {
        return 15;
    }

    @Override
    public void renderCarried(PlayerModel<?> rider, HumanoidArm side, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        var base = ItemRenderer.getFoilBufferDirect(buffer, renderType(TEXTURE), false, stack.hasFoil());
        SkiPatternRenderer.LayerRenderer<SkiModel> geometry = (m, vc, color) -> m.renderCarriedPair(rider, side, poseStack, vc, packedLight, color);
        if(patterns != null) patterns.renderWithPatterns(this, stack, buffer, base, geometry);
        else geometry.render(this, base, -1);
    }

    private void renderCarriedPair(PlayerModel<?> rider, HumanoidArm side, PoseStack ps, VertexConsumer vc, int light, int color) {
        float s = side == HumanoidArm.RIGHT ? 1 : -1;
        ps.pushPose();
        rider.body.translateAndRotate(ps);
        ps.translate(-s * CARRY_SHOULDER_X / 16f, CARRY_HEIGHT / 16f, 0);
        ps.mulPose(Axis.YP.rotationDegrees(s * CARRY_YAW));
        ps.mulPose(Axis.XP.rotationDegrees(CARRY_PITCH));
        ps.translate(0, 0, CARRY_CONTACT / 16f);
        renderSkiOnly(ps, vc, light, OverlayTexture.NO_OVERLAY, color);
        ps.mulPose(Axis.ZP.rotationDegrees(180));
        renderSkiOnly(ps, vc, light, OverlayTexture.NO_OVERLAY, color);
        ps.popPose();
    }

    @Override
    public void renderStanding(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0, 0, -2 / 16f);
        var base = ItemRenderer.getFoilBufferDirect(buffer, renderType(TEXTURE), false, stack.hasFoil());
        SkiPatternRenderer.LayerRenderer<SkiModel> geometry = (m, vc, color) -> {
            for(int side = -1; side <= 1; side += 2) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(side * 90));
                poseStack.mulPose(Axis.XP.rotationDegrees(90));
                m.renderSkiOnly(poseStack, vc, packedLight, packedOverlay, color);
                poseStack.popPose();
            }
        };
        if(patterns != null) patterns.renderWithPatterns(this, stack, buffer, base, geometry);
        else geometry.render(this, base, -1);
        poseStack.popPose();
    }

    @Override
    public void renderOnRider(PlayerModel<?> rider, Player player, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick) {
        boolean flat = SkiPhysics.state(player).isActive();
        float rightTilt = SkiAnimation.poleTilt(rider.rightArm, player, partialTick);
        float leftTilt = SkiAnimation.poleTilt(rider.leftArm, player, partialTick);
        var base = ItemRenderer.getFoilBufferDirect(buffer, renderType(TEXTURE), false, stack.hasFoil());
        SkiPatternRenderer.LayerRenderer<SkiModel> geometry = (m, vc, color) -> m.renderEquipment(rider, poseStack, vc, packedLight, color, flat, rightTilt, leftTilt);
        if(patterns != null) patterns.renderWithPatterns(this, stack, buffer, base, geometry);
        else geometry.render(this, base, -1);
    }

    @Override
    public void renderOnFeet(PlayerModel<?> rider, Player player, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean flat = SkiPhysics.state(player).isActive();
        var base = ItemRenderer.getFoilBufferDirect(buffer, renderType(TEXTURE), false, stack.hasFoil());
        SkiPatternRenderer.LayerRenderer<SkiModel> geometry = (m, vc, color) -> m.renderSkis(rider, poseStack, vc, packedLight, color, flat);
        if(patterns != null) patterns.renderWithPatterns(this, stack, buffer, base, geometry);
        else geometry.render(this, base, -1);
    }

    private void renderEquipment(PlayerModel<?> rider, PoseStack ps, VertexConsumer vc, int light, int color, boolean flat, float rightTilt, float leftTilt) {
        renderSkis(rider, ps, vc, light, color, flat);
        renderPoleOnArm(rider.rightArm, ps, vc, light, true, color, rightTilt);
        renderPoleOnArm(rider.leftArm, ps, vc, light, false, color, leftTilt);
    }

    private void renderSkis(PlayerModel<?> rider, PoseStack ps, VertexConsumer vc, int light, int color, boolean flat) {
        for(ModelPart leg : new ModelPart[]{rider.rightLeg, rider.leftLeg}) {
            ps.pushPose();
            SkiBodyTransform.applySki(ps, leg, flat);
            renderSkiOnly(ps, vc, light, OverlayTexture.NO_OVERLAY, color);
            ps.popPose();
        }
    }

    private void renderPoleOnArm(ModelPart arm, PoseStack ps, VertexConsumer vc, int light, boolean isRightArm, int color, float tilt) {
        ps.pushPose();
        arm.translateAndRotate(ps);
        renderPoleInHand(ps, vc, light, isRightArm, tilt, color);
        ps.popPose();
    }

    public static final float FLYING_LEG_BACK = 0.25f;

    @Override
    public void poseFlying(PlayerModel<?> m) {
        m.rightLeg.setPos(-1.9f, 12, 0);
        m.rightLeg.setRotation(FLYING_LEG_BACK, 0, 0);
        m.leftLeg.setPos(1.9f, 12, 0);
        m.leftLeg.setRotation(FLYING_LEG_BACK, 0, 0);
    }

    @Override
    public void poseRider(PlayerModel<?> m, SkiState state, float partialTick, float curve) {
        m.head.x = curve(curve, -3, 0, 3);
        m.head.y = curve(curve, 8, 0, 8);
        m.head.z = -Mth.abs(curve);
        m.head.yRot = Mth.clamp(m.head.yRot, -Mth.HALF_PI, Mth.HALF_PI);
        m.head.zRot = -0.2f * curve;

        m.body.x = curve(curve, -2, 0, 2);
        m.body.y = curve(curve, 7, 0, 7);
        m.body.z = curve(curve, -1, 0, -1);
        m.body.xRot = 0.2182f * Mth.abs(curve);
        m.body.yRot = 0;
        m.body.zRot = -0.7854f * curve;

        m.rightArm.x = curve(curve, -6, -5, -2);
        m.rightArm.y = curve(curve, 12, 2, 4);
        m.rightArm.z = 0;
        m.rightArm.xRot = 0;
        m.rightArm.yRot = 0;
        m.rightArm.zRot = curve(curve, 0.3927f, 0, 1.2654f);

        m.leftArm.x = curve(curve, 2, 5, 6);
        m.leftArm.y = curve(curve, 4, 2, 12);
        m.leftArm.z = 0;
        m.leftArm.xRot = 0;
        m.leftArm.yRot = 0;
        m.leftArm.zRot = curve(curve, -1.2654f, 0, -0.3927f);

        m.rightLeg.x = curve(curve, 1.1f, -1.9f, -8.1f);
        m.rightLeg.y = curve(curve, 14, 12, 14);
        m.rightLeg.z = curve(curve, -2, 0, 0);
        m.rightLeg.xRot = 0;
        m.rightLeg.yRot = 0;
        m.rightLeg.zRot = -0.7418f * curve;

        m.leftLeg.x = curve(curve, 8.1f, 1.9f, -1.1f);
        m.leftLeg.y = curve(curve, 14, 12, 14);
        m.leftLeg.z = curve(curve, 0, 0, -2);
        m.leftLeg.xRot = 0;
        m.leftLeg.yRot = 0;
        m.leftLeg.zRot = -0.7418f * curve;

        tuck(m, state.getTuckAnim(partialTick));
        snowplow(m, state.getPlowAnim(partialTick));
        sideBrake(m, state.getSideAnim(partialTick));
        float push = state.getPushAnim(partialTick) * Mth.sin(Mth.PI * state.getPushProgress(partialTick, CarverConfig.PUSH_COOLDOWN.get()));
        push(m, push, state.getPushSide());
        glide(m, state.getGlideAnim(partialTick));
        flip(m, state.getFlipAnim(partialTick));
        spin(m, state.getSpinAnim(partialTick));
    }

    public static final float GLIDE_PITCH = 1.0f;
    public static final float GLIDE_V = 0.35f;

    private static void glide(PlayerModel<?> m, float w) {
        if(w <= 0) return;
        float shoulderY = 4 + 2 * Mth.cos(GLIDE_PITCH);
        float shoulderZ = -5 + 2 * Mth.sin(GLIDE_PITCH);
        SnowGearModel.position(m.head, w, 0, 4, -5);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        SnowGearModel.pose(m.body, w, 0, 4, -5, GLIDE_PITCH, 0, 0);
        SnowGearModel.pose(m.rightArm, w, -5, shoulderY, shoulderZ, GLIDE_PITCH + 0.3f, 0, 0.15f);
        SnowGearModel.pose(m.leftArm, w, 5, shoulderY, shoulderZ, GLIDE_PITCH + 0.3f, 0, -0.15f);
        SnowGearModel.pose(m.rightLeg, w, -2.5f, 11, 4, 0.15f, GLIDE_V, 0);
        SnowGearModel.pose(m.leftLeg, w, 2.5f, 11, 4, 0.15f, -GLIDE_V, 0);
    }

    public static final float FLIP_LEG_PITCH = 1.2f;
    public static final float SPIN_TWIST = 0.7f;

    private static void flip(PlayerModel<?> m, float flip) {
        float w = Mth.abs(flip);
        if(w <= 0) return;
        float curl = flip > 0 ? 0.95f : 0.7f;
        SnowGearModel.position(m.head, w, 0, 6, -2);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        SnowGearModel.pose(m.body, w, 0, 6, -1, curl, 0, 0);
        SnowGearModel.pose(m.rightLeg, w, -2.2f, 14, 6, -FLIP_LEG_PITCH, 0, 0.1f);
        SnowGearModel.pose(m.leftLeg, w, 2.2f, 14, 6, -FLIP_LEG_PITCH, 0, -0.1f);
        SnowGearModel.position(m.rightArm, w, -5, 7.5f, -1);
        SnowGearModel.position(m.leftArm, w, 5, 7.5f, -1);
        SnowGearModel.aim(m.rightArm, w, -3, 17, -6);
        SnowGearModel.aim(m.leftArm, w, 3, 17, -6);
    }

    private static void spin(PlayerModel<?> m, float spin) {
        float w = Mth.abs(spin);
        if(w <= 0) return;
        float twist = SPIN_TWIST * spin;
        float cos = Mth.cos(twist);
        float sin = Mth.sin(twist);
        for(ModelPart arm : new ModelPart[]{m.rightArm, m.leftArm}) {
            float dx = arm.x - m.body.x;
            float dz = arm.z - m.body.z;
            arm.x = m.body.x + dx * cos + dz * sin;
            arm.z = m.body.z - dx * sin + dz * cos;
            arm.yRot += twist;
        }
        m.rightArm.zRot = Mth.lerp(w, m.rightArm.zRot, 1.1f);
        m.leftArm.zRot = Mth.lerp(w, m.leftArm.zRot, -1.1f);
        m.body.yRot += twist;
        m.head.yRot = Mth.clamp(m.head.yRot + 0.6f * spin, -Mth.HALF_PI, Mth.HALF_PI);
    }

    private static void tuck(PlayerModel<?> m, float w) {
        if(w <= 0) return;
        SnowGearModel.position(m.head, w, 0, 6, -2);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        SnowGearModel.pose(m.body, w, 0, 6, -1, 0.75f, 0, 0);
        SnowGearModel.pose(m.rightArm, w, -5, 7.5f, -2, -1.3f, -0.35f, 0.1f);
        SnowGearModel.pose(m.leftArm, w, 5, 7.5f, -2, -1.3f, 0.35f, -0.1f);
        float legY = 24 - 12 * Mth.cos(TUCK_LEG_PITCH);
        SnowGearModel.pose(m.rightLeg, w, -2.2f, legY, 5, -TUCK_LEG_PITCH, 0, 0);
        SnowGearModel.pose(m.leftLeg, w, 2.2f, legY, 5, -TUCK_LEG_PITCH, 0, 0);
    }

    private static void snowplow(PlayerModel<?> m, float w) {
        if(w <= 0) return;
        SnowGearModel.position(m.head, w, 0, 2, -0.5f);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        SnowGearModel.pose(m.body, w, 0, 2, -0.5f, 0.35f, 0, 0);
        SnowGearModel.pose(m.rightArm, w, -5, 4, -0.5f, -0.45f, 0, 0.35f);
        SnowGearModel.pose(m.leftArm, w, 5, 4, -0.5f, -0.45f, 0, -0.35f);
        SnowGearModel.pose(m.rightLeg, w, -3.6f, 13, 1.5f, 0, -0.35f, 0.15f);
        SnowGearModel.pose(m.leftLeg, w, 3.6f, 13, 1.5f, 0, 0.35f, -0.15f);
    }

    private static void sideBrake(PlayerModel<?> m, float side) {
        float w = Mth.abs(side);
        if(w <= 0) return;
        float d = Math.signum(side);
        float twist = -0.6f * d;
        float shoulderX = 5 * Mth.cos(twist);
        float shoulderZ = 5 * Mth.sin(twist);
        SnowGearModel.position(m.head, w, 0, 3, -0.5f);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        SnowGearModel.pose(m.body, w, 0, 3, -0.5f, 0.3f, twist, 0);
        SnowGearModel.pose(m.rightArm, w, -shoulderX, 5, shoulderZ - 0.5f, -0.4f, twist, 0.5f);
        SnowGearModel.pose(m.leftArm, w, shoulderX, 5, -shoulderZ - 0.5f, -0.4f, twist, -0.5f);
        SnowGearModel.pose(m.rightLeg, w, -2.4f, 13, 1.5f, 0, 0, -0.3f * d);
        SnowGearModel.pose(m.leftLeg, w, 2.4f, 13, 1.5f, 0, 0, -0.3f * d);
    }

    private static void push(PlayerModel<?> m, float w, int side) {
        if(w <= 0) return;
        float s = side;
        ModelPart pushLeg = side > 0 ? m.rightLeg : m.leftLeg;
        ModelPart glideLeg = side > 0 ? m.leftLeg : m.rightLeg;
        float shift = 1.2f * s;
        SnowGearModel.position(m.head, w, shift, 1, -0.5f);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        SnowGearModel.pose(m.body, w, shift, 1, 0, 0.25f, 0, 0.15f * s);
        SnowGearModel.pose(m.rightArm, w, -5 + shift, 3, 0, 0.6f * s, 0, 0);
        SnowGearModel.pose(m.leftArm, w, 5 + shift, 3, 0, -0.6f * s, 0, 0);
        SnowGearModel.pose(pushLeg, w, -3.5f * s, 12, 1.5f, 0, 0.4f * s, 0.3f * s);
        SnowGearModel.pose(glideLeg, w, 1.9f * s, 13, -0.5f, 0, 0, 0);
    }

    private static float curve(float x, float a, float b, float c) {
        float f = (1-Mth.cos(x*Mth.PI))/2;
        float m = x > 0 ? a : c;
        return f*(m-b) + b;
    }
}
