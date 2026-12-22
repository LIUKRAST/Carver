package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liukrast.carver.client.model.SnowboardModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SnowboardItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final float SCALE = 0.6f;
    private SnowboardModel model;

    public SnowboardItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        var models = Minecraft.getInstance().getEntityModels();
        model = new SnowboardModel(models.bakeLayer(SnowboardModel.LAYER)).withPatterns(SkiPatternRenderer.snowboard(models));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if(context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) return;
        if(SkiFirstPersonRenderer.hidesInHand(context)) return;
        if(model == null) onResourceManagerReload(Minecraft.getInstance().getResourceManager());
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.scale(SCALE, -SCALE, -SCALE);
        var base = ItemRenderer.getFoilBufferDirect(buffer, model.renderType(SnowboardModel.TEXTURE), true, stack.hasFoil());
        model.renderDecorated(stack, poseStack, buffer, base, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
