package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.liukrast.carver.client.model.SkiAnimation;
import net.liukrast.carver.client.model.SkiModel;
import net.liukrast.carver.client.model.SnowboardModel;
import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SkiLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final float CARRY_SHOULDER_X = 6f;
    private static final float CARRY_HEIGHT = -2.5f;
    private static final float CARRY_PITCH = 40f;
    private static final float CARRY_YAW = 6f;
    private static final float CARRY_CONTACT = 11f;

    private final SkiModel model;
    private final SnowboardModel boardModel;
    private final SkiPatternRenderer patterns;

    public SkiLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
        super(parent);
        this.model = new SkiModel(models.bakeLayer(SkiModel.LAYER));
        this.boardModel = new SnowboardModel(models.bakeLayer(SnowboardModel.LAYER));
        this.patterns = new SkiPatternRenderer(models);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        PlayerModel<AbstractClientPlayer> pm = getParentModel();

        if(SkiPhysics.isSnowboarding(player)) {
            ItemStack board = player.getItemBySlot(EquipmentSlot.FEET);
            poseStack.pushPose();
            SkiBodyTransform.applyBoard(poseStack);
            var vc = ItemRenderer.getFoilBufferDirect(buffer, boardModel.renderType(SnowboardModel.TEXTURE), false, board.hasFoil());
            boardModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        } else if(SkiPhysics.isWearingSkis(player)) {
            ItemStack skis = player.getItemBySlot(EquipmentSlot.FEET);
            boolean flatSkis = SkiPhysics.state(player).isActive();
            float rightTilt = SkiAnimation.poleTilt(pm.rightArm, player, partialTick);
            float leftTilt = SkiAnimation.poleTilt(pm.leftArm, player, partialTick);
            patterns.renderWithPatterns(model, skis, buffer, buffer.getBuffer(model.renderType(SkiModel.TEXTURE)),
                    (m, vc, color) -> renderEquipment(m, pm, poseStack, vc, packedLight, color, flatSkis, rightTilt, leftTilt));
        }

        HumanoidArm carryArm = SkiAnimation.carryArm(player);
        if(carryArm != null) {
            ItemStack carried = carryArm == player.getMainArm() ? player.getMainHandItem() : player.getOffhandItem();
            var base = ItemRenderer.getFoilBufferDirect(buffer, model.renderType(SkiModel.TEXTURE), false, carried.hasFoil());
            patterns.renderWithPatterns(model, carried, buffer, base,
                    (m, vc, color) -> renderCarried(m, pm, carryArm, poseStack, vc, packedLight, color));
        }
    }

    private static void renderCarried(SkiModel model, PlayerModel<?> pm, HumanoidArm side, PoseStack ps, VertexConsumer vc, int light, int color) {
        float s = side == HumanoidArm.RIGHT ? 1 : -1;
        ps.pushPose();
        pm.body.translateAndRotate(ps);
        ps.translate(-s * CARRY_SHOULDER_X / 16f, CARRY_HEIGHT / 16f, 0);
        ps.mulPose(Axis.YP.rotationDegrees(s * CARRY_YAW));
        ps.mulPose(Axis.XP.rotationDegrees(CARRY_PITCH));
        ps.translate(0, 0, CARRY_CONTACT / 16f);
        model.renderSkiOnly(ps, vc, light, OverlayTexture.NO_OVERLAY, color);
        ps.mulPose(Axis.ZP.rotationDegrees(180));
        model.renderSkiOnly(ps, vc, light, OverlayTexture.NO_OVERLAY, color);
        ps.popPose();
    }

    private static void renderEquipment(SkiModel model, PlayerModel<?> pm, PoseStack ps, VertexConsumer vc, int light, int color, boolean flatSkis, float rightTilt, float leftTilt) {
        for(ModelPart leg : new ModelPart[]{pm.rightLeg, pm.leftLeg}) {
            ps.pushPose();
            SkiBodyTransform.applySki(ps, leg, flatSkis);
            model.renderSkiOnly(ps, vc, light, OverlayTexture.NO_OVERLAY, color);
            ps.popPose();
        }
        renderPoleOnArm(model, pm.rightArm, ps, vc, light, true, color, rightTilt);
        renderPoleOnArm(model, pm.leftArm, ps, vc, light, false, color, leftTilt);
    }

    private static void renderPoleOnArm(SkiModel model, ModelPart arm, PoseStack ps, VertexConsumer vc, int light, boolean isRightArm, int color, float tilt) {
        ps.pushPose();
        arm.translateAndRotate(ps);
        model.renderPoleInHand(ps, vc, light, isRightArm, tilt, color);
        ps.popPose();
    }
}
