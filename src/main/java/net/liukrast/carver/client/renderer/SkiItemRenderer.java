package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.liukrast.carver.client.model.SkiModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SkiItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final float SKI_GAP = 0.5f;

    private final EntityModelSet models;
    private SkiModel model;
    private SkiPatternRenderer<SkiModel> patterns;

    public SkiItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.models = Minecraft.getInstance().getEntityModels();
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        model = new SkiModel(models.bakeLayer(SkiModel.LAYER));
        patterns = SkiPatternRenderer.skis(models);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if(context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) return;
        if(SkiFirstPersonRenderer.hidesInHand(context)) return;
        if(model == null) onResourceManagerReload(Minecraft.getInstance().getResourceManager());

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(180));
        poseStack.mulPose(Axis.XP.rotationDegrees(90));
        poseStack.translate(0, 0.5f/16f, 14/16f);

        var base = ItemRenderer.getFoilBufferDirect(buffer, model.renderType(SkiModel.TEXTURE), true, stack.hasFoil());
        patterns.renderWithPatterns(model, stack, buffer, base, (m, vc, color) -> {
            for(int side = -1; side <= 1; side += 2) {
                poseStack.pushPose();
                poseStack.translate(side * (2 + SKI_GAP / 2) / 16f, 0, 0);
                m.renderSkiOnly(poseStack, vc, packedLight, packedOverlay, color);
                poseStack.popPose();
            }
        });
        poseStack.popPose();
    }
}
