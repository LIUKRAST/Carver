package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.liukrast.carver.client.model.SnowGearModel;
import net.liukrast.carver.client.model.SnowGearModels;
import net.liukrast.carver.world.level.block.StandBlock;
import net.liukrast.carver.world.level.block.entity.StandBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class StandRenderer implements BlockEntityRenderer<StandBlockEntity> {
    private static final float REST_Y = 2f;
    private static final float REST_Z = 5f;
    private static final float LEAN = (float) Math.atan2(14 - REST_Z, 24 - REST_Y);

    public StandRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(StandBlockEntity stand, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5f, 0, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - stand.getBlockState().getValue(StandBlock.FACING).toYRot()));
        poseStack.translate(0, REST_Y / 16f, REST_Z / 16f - 0.5f);
        poseStack.mulPose(Axis.XP.rotation(LEAN));
        for(int slot = 0; slot < StandBlockEntity.SLOTS; slot++) {
            ItemStack gear = stand.getItem(slot);
            SnowGearModel model = SnowGearModels.get(gear);
            if(model == null) continue;
            poseStack.pushPose();
            poseStack.translate((slot - (StandBlockEntity.SLOTS - 1) / 2f) * StandBlock.SLOT_WIDTH / 16f, 0, 0);
            model.renderStanding(gear, poseStack, buffer, packedLight, packedOverlay);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(StandBlockEntity stand) {
        return new AABB(stand.getBlockPos()).expandTowards(0, 1, 0).inflate(0.25);
    }
}
