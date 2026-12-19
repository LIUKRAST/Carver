package net.liukrast.carver.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiState;
import net.liukrast.carver.client.renderer.SkiBodyTransform;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SnowboardModel extends Model implements SnowGearModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(CarverConstants.id("snowboard"), "main");
    public static final ResourceLocation TEXTURE = CarverConstants.id("textures/entity/snowboard.png");

    private final ModelPart board;

    public SnowboardModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.board = root.getChild("board");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "board",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-12, 0, -4.5f, 24, 1, 9)
                        .texOffs(0, 10).addBox(12, -1, -4.5f, 2, 1, 9)
                        .texOffs(0, 20).addBox(-14, -1, -4.5f, 2, 1, 9)
                        .texOffs(24, 10).addBox(-6.5f, -2, -3, 3, 2, 6)
                        .texOffs(24, 20).addBox(3.5f, -2, -3, 3, 2, 6),
                PartPose.ZERO
        );
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        board.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public static final float KNEE = 0.45f;
    public static final float TUCK_KNEE = 0.85f;
    public static final float BODY_PITCH = 0.25f;
    public static final float LEG_X = 4.2f;

    @Override
    public void renderOnRider(PlayerModel<?> rider, Player player, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick) {
        poseStack.pushPose();
        SkiBodyTransform.applyBoard(poseStack);
        var vc = ItemRenderer.getFoilBufferDirect(buffer, renderType(TEXTURE), false, stack.hasFoil());
        renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public void poseRider(PlayerModel<?> m, SkiState state, float partialTick, float curve) {
        float tuck = state.getTuckAnim(partialTick);
        float brake = Math.max(state.getPlowAnim(partialTick), Mth.abs(state.getSideAnim(partialTick)));
        float knee = Mth.lerp(tuck, KNEE, TUCK_KNEE) + 0.15f * brake;
        float legY = 24 - 12 * Mth.cos(knee);
        float legZ = 12 * Mth.sin(knee);
        float pitch = BODY_PITCH + 0.35f * curve - 0.35f * brake + 0.3f * tuck;
        float bodyY = legY - 12;
        float bodyZ = legZ - 12 * Mth.sin(pitch);
        float shoulderY = bodyY + 2 * Mth.cos(pitch);
        float shoulderZ = bodyZ + 2 * Mth.sin(pitch);
        float spread = 0.55f + 0.3f * brake - 0.25f * tuck;

        m.head.x = 0;
        m.head.y = bodyY;
        m.head.z = bodyZ;
        m.head.yRot = Mth.clamp(m.head.yRot, -Mth.HALF_PI, Mth.HALF_PI);
        m.head.zRot = 0;

        m.body.setPos(0, bodyY, bodyZ);
        m.body.setRotation(pitch, 0, 0);

        m.rightArm.setPos(-5, shoulderY, shoulderZ);
        m.rightArm.setRotation(-0.3f * pitch - 0.4f * tuck, 0, spread);
        m.leftArm.setPos(5, shoulderY, shoulderZ);
        m.leftArm.setRotation(-0.3f * pitch - 0.4f * tuck, 0, -spread);

        m.rightLeg.setPos(-LEG_X, legY, legZ);
        m.rightLeg.setRotation(-knee, 0, 0.08f);
        m.leftLeg.setPos(LEG_X, legY, legZ);
        m.leftLeg.setRotation(-knee, 0, -0.08f);
    }
}
