package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.client.model.SkiModel;
import net.liukrast.carver.world.item.SkisItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SkiPatternRenderer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation BASE_ASSET = BannerPatterns.BASE.location();
    private static final Map<ResourceLocation, Optional<ResourceLocation>> TEXTURES = new HashMap<>();

    private final SkiModel model;

    public SkiPatternRenderer(EntityModelSet models) {
        this.model = new SkiModel(models.bakeLayer(SkiModel.PATTERN_LAYER));
    }

    public static void clearCache() {
        TEXTURES.clear();
    }

    @FunctionalInterface
    public interface LayerRenderer {
        void render(SkiModel model, VertexConsumer buffer, int color);
    }

    public void renderWithPatterns(SkiModel model, ItemStack skis, MultiBufferSource buffer, VertexConsumer base, LayerRenderer geometry) {
        geometry.render(model, base, -1);
        if(SkisItem.isDecorated(skis)) render(skis, buffer, geometry);
    }

    public void render(ItemStack skis, MultiBufferSource buffer, LayerRenderer renderer) {
        DyeColor base = skis.get(DataComponents.BASE_COLOR);
        if(base != null) renderLayer(BASE_ASSET, base, buffer, renderer);
        for(var layer : skis.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers()) {
            renderLayer(layer.pattern().value().assetId(), layer.color(), buffer, renderer);
        }
    }

    private void renderLayer(ResourceLocation asset, DyeColor color, MultiBufferSource buffer, LayerRenderer renderer) {
        ResourceLocation texture = texture(asset).orElse(null);
        if(texture == null) return;
        renderer.render(model, buffer.getBuffer(RenderType.entityTranslucent(texture)), color.getTextureDiffuseColor());
    }

    private static Optional<ResourceLocation> texture(ResourceLocation asset) {
        return TEXTURES.computeIfAbsent(asset, a -> {
            ResourceLocation texture = CarverConstants.id("textures/entity/ski_pattern/" + a.getNamespace() + "/" + a.getPath() + ".png");
            if(Minecraft.getInstance().getResourceManager().getResource(texture).isPresent()) return Optional.of(texture);
            LOGGER.warn("Missing ski pattern texture {} for banner pattern {}", texture, a);
            return Optional.empty();
        });
    }
}
