package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Function;

@ParametersAreNonnullByDefault
public class ModelItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final ModelLayerLocation layer;
    private final ResourceLocation texture;
    private final Function<ModelPart, Model> factory;
    private final float scale;
    private Model model;

    public ModelItemRenderer(ModelLayerLocation layer, ResourceLocation texture, Function<ModelPart, Model> factory, float scale) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.layer = layer;
        this.texture = texture;
        this.factory = factory;
        this.scale = scale;
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        model = factory.apply(Minecraft.getInstance().getEntityModels().bakeLayer(layer));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if(model == null) onResourceManagerReload(Minecraft.getInstance().getResourceManager());
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.scale(scale, -scale, -scale);
        var vc = ItemRenderer.getFoilBufferDirect(buffer, model.renderType(texture), true, stack.hasFoil());
        model.renderToBuffer(poseStack, vc, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
