package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liukrast.carver.client.model.SnowboardModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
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
        model = new SnowboardModel(Minecraft.getInstance().getEntityModels().bakeLayer(SnowboardModel.LAYER));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if(context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) return;
        if(SkiFirstPersonRenderer.hidesInHand(context)) return;
        if(model == null) onResourceManagerReload(Minecraft.getInstance().getResourceManager());
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.scale(SCALE, -SCALE, -SCALE);
        model.renderToBuffer(poseStack, GearBuffers.item(stack, model.renderType(stack), buffer), packedLight, packedOverlay);
        poseStack.popPose();
    }
}
