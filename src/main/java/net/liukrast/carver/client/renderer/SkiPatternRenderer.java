package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.client.model.SkiModel;
import net.liukrast.carver.client.model.SnowboardModel;
import net.liukrast.carver.world.item.SnowGearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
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

public class SkiPatternRenderer<M extends Model> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation BASE_ASSET = BannerPatterns.BASE.location();
    private static final Map<String, Optional<ResourceLocation>> TEXTURES = new HashMap<>();
    public static final String SKI_FOLDER = "ski_pattern";
    public static final String SNOWBOARD_FOLDER = "snowboard_pattern";

    private final M model;
    private final String folder;

    public SkiPatternRenderer(M model, String folder) {
        this.model = model;
        this.folder = folder;
    }

    public static SkiPatternRenderer<SkiModel> skis(EntityModelSet models) {
        return new SkiPatternRenderer<>(new SkiModel(models.bakeLayer(SkiModel.PATTERN_LAYER)), SKI_FOLDER);
    }

    public static SkiPatternRenderer<SnowboardModel> snowboard(EntityModelSet models) {
        return new SkiPatternRenderer<>(new SnowboardModel(models.bakeLayer(SnowboardModel.LAYER)), SNOWBOARD_FOLDER);
    }

    public static void clearCache() {
        TEXTURES.clear();
    }

    @FunctionalInterface
    public interface LayerRenderer<M> {
        void render(M model, VertexConsumer buffer, int color);
    }

    public void renderWithPatterns(M model, ItemStack gear, MultiBufferSource buffer, VertexConsumer base, LayerRenderer<M> geometry) {
        geometry.render(model, base, -1);
        if(SnowGearItem.isDecorated(gear)) render(gear, buffer, geometry);
    }

    public void render(ItemStack gear, MultiBufferSource buffer, LayerRenderer<M> renderer) {
        DyeColor base = gear.get(DataComponents.BASE_COLOR);
        if(base != null) renderLayer(BASE_ASSET, base, buffer, renderer);
        for(var layer : gear.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers()) {
            renderLayer(layer.pattern().value().assetId(), layer.color(), buffer, renderer);
        }
    }

    private void renderLayer(ResourceLocation asset, DyeColor color, MultiBufferSource buffer, LayerRenderer<M> renderer) {
        ResourceLocation texture = texture(folder, asset).orElse(null);
        if(texture == null) return;
        renderer.render(model, buffer.getBuffer(RenderType.entityTranslucent(texture)), color.getTextureDiffuseColor());
    }

    private static Optional<ResourceLocation> texture(String folder, ResourceLocation asset) {
        return TEXTURES.computeIfAbsent(folder + "/" + asset, k -> {
            ResourceLocation texture = CarverConstants.id("textures/entity/" + folder + "/" + asset.getNamespace() + "/" + asset.getPath() + ".png");
            if(Minecraft.getInstance().getResourceManager().getResource(texture).isPresent()) return Optional.of(texture);
            LOGGER.warn("Missing {} texture {} for banner pattern {}", folder, texture, asset);
            return Optional.empty();
        });
    }
}
