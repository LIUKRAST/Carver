package net.liukrast.carver.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.client.renderer.SkiPatternRenderer;
import net.liukrast.carver.physics.SkiState;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SnowboardModel extends Model implements SnowGearModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(CarverConstants.id("snowboard"), "main");
    public static final ResourceLocation TEXTURE = CarverConstants.id("textures/entity/snowboard.png");

    private final ModelPart board;
    @Nullable
    private SkiPatternRenderer<SnowboardModel> patterns;

    public SnowboardModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.board = root.getChild("board");
    }

    public static final float BINDING_X = 4;
    private static final float BINDING_INFLATE = 0.3f;

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation binding = new CubeDeformation(BINDING_INFLATE);
        root.addOrReplaceChild(
                "board",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4, -12, 0, 8, 24, 1)
                        .texOffs(18, 0).addBox(-2, -BINDING_X - 2, -2, 4, 4, 2, binding)
                        .texOffs(18, 0).addBox(-2, BINDING_X - 2, -2, 4, 4, 2, binding),
                PartPose.rotation(-Mth.HALF_PI, Mth.HALF_PI, 0)
        );
        return LayerDefinition.create(mesh, 32, 32);
    }

    public SnowboardModel withPatterns(SkiPatternRenderer<SnowboardModel> patterns) {
        this.patterns = patterns;
        return this;
    }

    public void renderDecorated(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, VertexConsumer base, int packedLight, int packedOverlay) {
        SkiPatternRenderer.LayerRenderer<SnowboardModel> geometry = (m, vc, color) -> m.renderToBuffer(poseStack, vc, packedLight, packedOverlay, color);
        if(patterns != null) patterns.renderWithPatterns(this, stack, buffer, base, geometry);
        else geometry.render(this, base, -1);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        board.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public static final float KNEE = 0.45f;
    public static final float TUCK_KNEE = 0.85f;
    public static final float AIR_LEG_BACK = 0.35f;
    public static final float BODY_PITCH = 0.25f;
    public static final float AIR_PITCH = 0.2f;
    public static final float FLIP_PITCH = 0.45f;
    public static final float LEG_SPLAY = 0.08f;
    public static final float AIR_SPREAD = 1.0f;
    public static final float SPIN_TWIST = 0.7f;

    private static final float CARRY_SHOULDER_X = 7f;
    private static final float CARRY_HEIGHT = 1f;
    private static final float CARRY_BACK = 2f;
    private static final float CARRY_PITCH = 35f;

    @Override
    public float carriedTilt() {
        return 50;
    }

    @Override
    public void renderCarried(PlayerModel<?> rider, HumanoidArm side, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float s = side == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.pushPose();
        rider.body.translateAndRotate(poseStack);
        poseStack.translate(-s * CARRY_SHOULDER_X / 16f, CARRY_HEIGHT / 16f, CARRY_BACK / 16f);
        poseStack.mulPose(Axis.XP.rotationDegrees(-CARRY_PITCH));
        poseStack.mulPose(Axis.ZP.rotationDegrees(s * 90));
        var vc = ItemRenderer.getFoilBufferDirect(buffer, renderType(TEXTURE), false, stack.hasFoil());
        renderDecorated(stack, poseStack, buffer, vc, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public void renderStanding(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate((2 + BINDING_INFLATE + 1) / 32f, 0, -4 / 16f);
        poseStack.mulPose(Axis.YP.rotationDegrees(90));
        poseStack.translate(0, 12 / 16f, -1 / 16f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(90));
        poseStack.mulPose(Axis.XP.rotationDegrees(90));
        var vc = ItemRenderer.getFoilBufferDirect(buffer, renderType(TEXTURE), false, stack.hasFoil());
        renderDecorated(stack, poseStack, buffer, vc, packedLight, packedOverlay);
        poseStack.popPose();
    }

    @Override
    public void renderOnRider(PlayerModel<?> rider, Player player, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick) {
        renderOnFeet(rider, player, stack, poseStack, buffer, packedLight);
    }

    @Override
    public void renderOnFeet(PlayerModel<?> rider, Player player, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        applyBoard(poseStack, rider);
        var vc = ItemRenderer.getFoilBufferDirect(buffer, renderType(TEXTURE), false, stack.hasFoil());
        renderDecorated(stack, poseStack, buffer, vc, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    public static void applyBoard(PoseStack poseStack, PlayerModel<?> rider) {
        Vector3f right = foot(rider.rightLeg);
        Vector3f left = foot(rider.leftLeg);
        poseStack.translate((right.x + left.x) / 32f, (right.y + left.y) / 32f, (right.z + left.z) / 32f);
        float roll = (float) Mth.atan2(left.y - right.y, left.x - right.x);
        if(roll != 0) poseStack.mulPose(Axis.ZP.rotation(roll));
    }

    private static Vector3f foot(ModelPart leg) {
        return new Quaternionf().rotationZYX(leg.zRot, leg.yRot, leg.xRot)
                .transform(new Vector3f(0, 12, 0))
                .add(leg.x, leg.y, leg.z);
    }

    @Override
    public void poseFlying(PlayerModel<?> m) {
        float hipX = BINDING_X - 12 * Mth.cos(AIR_LEG_BACK) * Mth.sin(LEG_SPLAY);
        m.rightLeg.setPos(-hipX, 12, 0);
        m.rightLeg.setRotation(AIR_LEG_BACK, 0, LEG_SPLAY);
        m.leftLeg.setPos(hipX, 12, 0);
        m.leftLeg.setRotation(AIR_LEG_BACK, 0, -LEG_SPLAY);
    }

    @Override
    public void poseRider(PlayerModel<?> m, SkiState state, float partialTick, float curve) {
        float air = state.getAirAnim(partialTick);
        float ground = 1 - air;
        float flip = Mth.abs(state.getFlipAnim(partialTick));
        float spin = state.getSpinAnim(partialTick);
        float tuck = state.getTuckAnim(partialTick) * ground;
        float brake = Math.max(state.getPlowAnim(partialTick), Mth.abs(state.getSideAnim(partialTick))) * ground;

        float groundKnee = Mth.lerp(tuck, KNEE, TUCK_KNEE) + 0.15f * brake;
        float hipKnee = Mth.lerp(air, groundKnee, KNEE);
        float legRot = Mth.lerp(air, -groundKnee, AIR_LEG_BACK);
        float splayCos = Mth.cos(LEG_SPLAY);
        float splaySin = Mth.sin(LEG_SPLAY);
        float hipY = 24 - 12 * Mth.cos(hipKnee) * splayCos;
        float hipX = BINDING_X - 12 * Mth.cos(legRot) * splaySin;
        float hipZ = 12 * Mth.sin(hipKnee);
        float feetY = hipY + 12 * Mth.cos(legRot) * splayCos;
        float feetZ = hipZ + 12 * Mth.sin(legRot);

        float pitch = BODY_PITCH + 0.35f * curve - 0.35f * brake + 0.3f * tuck + air * (AIR_PITCH + FLIP_PITCH * flip);
        float bodyY = hipY - 12 * Mth.cos(pitch);
        float bodyZ = hipZ - 12 * Mth.sin(pitch);
        float shoulderY = bodyY + 2 * Mth.cos(pitch);
        float shoulderZ = bodyZ + 2 * Mth.sin(pitch);
        float twist = SPIN_TWIST * spin;
        float shoulderX = 5 * Mth.cos(twist);
        float shoulderShift = 5 * Mth.sin(twist);

        m.head.x = 0;
        m.head.y = bodyY;
        m.head.z = bodyZ;
        m.head.yRot = Mth.clamp(m.head.yRot + 0.6f * spin, -Mth.HALF_PI, Mth.HALF_PI);
        m.head.zRot = 0;

        m.body.setPos(0, bodyY, bodyZ);
        m.body.setRotation(pitch, twist, 0);

        float spread = Mth.lerp(air, 0.55f + 0.3f * brake - 0.25f * tuck, AIR_SPREAD) + 0.4f * Mth.abs(spin);
        float armPitch = Mth.lerp(air, -0.3f * pitch - 0.4f * tuck, -0.5f);
        m.rightArm.setPos(-shoulderX, shoulderY, shoulderZ + shoulderShift);
        m.rightArm.setRotation(armPitch, twist, spread);
        m.leftArm.setPos(shoulderX, shoulderY, shoulderZ - shoulderShift);
        m.leftArm.setRotation(armPitch, twist, -spread - 0.3f * flip);

        SnowGearModel.aim(m.rightArm, flip, -2, feetY - 1, feetZ - 4.5f);

        m.rightLeg.setPos(-hipX, hipY, hipZ);
        m.rightLeg.setRotation(legRot, 0, LEG_SPLAY);
        m.leftLeg.setPos(hipX, hipY, hipZ);
        m.leftLeg.setRotation(legRot, 0, -LEG_SPLAY);
    }
}
