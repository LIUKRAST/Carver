package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.world.item.SnowGearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public final class GearTextures {
    public static final String SKI_PATTERNS = "ski_pattern";
    public static final String SNOWBOARD_PATTERNS = "snowboard_pattern";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_DECORATED = 512;
    private static final Map<Decoration, ResourceLocation> DECORATED = new LinkedHashMap<>(16, 0.75f, true);
    private static int nextId;

    private record Decoration(Item item, String folder, @Nullable DyeColor base, BannerPatternLayers patterns) {}

    private GearTextures() {}

    public static ResourceLocation wood(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).withPath(path -> "textures/entity/" + path + ".png");
    }

    public static ResourceLocation decorated(ItemStack gear, String folder) {
        if(!SnowGearItem.isDecorated(gear)) return wood(gear.getItem());
        var decoration = new Decoration(gear.getItem(), folder, gear.get(DataComponents.BASE_COLOR), gear.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
        ResourceLocation texture = DECORATED.get(decoration);
        if(texture != null) return texture;
        if(DECORATED.size() >= MAX_DECORATED) releaseEldest();
        texture = compose(decoration);
        DECORATED.put(decoration, texture);
        return texture;
    }

    public static void clear() {
        while(!DECORATED.isEmpty()) releaseEldest();
    }

    private static void releaseEldest() {
        var eldest = DECORATED.entrySet().iterator();
        ResourceLocation texture = eldest.next().getValue();
        eldest.remove();
        if(texture.getPath().startsWith("dynamic/")) Minecraft.getInstance().getTextureManager().release(texture);
    }

    private static ResourceLocation compose(Decoration decoration) {
        ResourceLocation wood = wood(decoration.item());
        NativeImage image = read(wood);
        if(image == null) return wood;
        if(decoration.base() != null) image = overlay(image, decoration.folder(), BannerPatterns.BASE.location(), decoration.base());
        for(var layer : decoration.patterns().layers()) image = overlay(image, decoration.folder(), layer.pattern().value().assetId(), layer.color());
        ResourceLocation id = CarverConstants.id("dynamic/gear/" + nextId++);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
        return id;
    }

    private static NativeImage overlay(NativeImage below, String folder, ResourceLocation pattern, DyeColor dye) {
        NativeImage above = read(CarverConstants.id("textures/entity/" + folder + "/" + pattern.getNamespace() + "/" + pattern.getPath() + ".png"));
        if(above == null) return below;
        int width = Math.max(below.getWidth(), above.getWidth());
        int height = Math.max(below.getHeight(), above.getHeight());
        int tint = FastColor.ABGR32.fromArgb32(dye.getTextureDiffuseColor());
        NativeImage result = new NativeImage(width, height, false);
        for(int y = 0; y < height; y++) for(int x = 0; x < width; x++) {
            int bottom = below.getPixelRGBA(x * below.getWidth() / width, y * below.getHeight() / height);
            int top = above.getPixelRGBA(x * above.getWidth() / width, y * above.getHeight() / height);
            result.setPixelRGBA(x, y, blend(bottom, top, tint));
        }
        below.close();
        above.close();
        return result;
    }

    private static int blend(int bottom, int top, int tint) {
        int topAlpha = FastColor.ABGR32.alpha(top);
        if(topAlpha == 0) return bottom;
        int bottomAlpha = FastColor.ABGR32.alpha(bottom) * (255 - topAlpha) / 255;
        int alpha = topAlpha + bottomAlpha;
        return FastColor.ABGR32.color(alpha,
                mix(FastColor.ABGR32.blue(bottom), bottomAlpha, FastColor.ABGR32.blue(top) * FastColor.ABGR32.blue(tint) / 255, topAlpha),
                mix(FastColor.ABGR32.green(bottom), bottomAlpha, FastColor.ABGR32.green(top) * FastColor.ABGR32.green(tint) / 255, topAlpha),
                mix(FastColor.ABGR32.red(bottom), bottomAlpha, FastColor.ABGR32.red(top) * FastColor.ABGR32.red(tint) / 255, topAlpha));
    }

    private static int mix(int bottom, int bottomAlpha, int top, int topAlpha) {
        return (bottom * bottomAlpha + top * topAlpha) / (bottomAlpha + topAlpha);
    }

    @Nullable
    private static NativeImage read(ResourceLocation texture) {
        var resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if(resource.isEmpty()) {
            LOGGER.warn("Missing snow gear texture {}", texture);
            return null;
        }
        try(InputStream stream = resource.get().open()) {
            return NativeImage.read(stream);
        } catch(IOException e) {
            LOGGER.warn("Could not read snow gear texture {}", texture, e);
            return null;
        }
    }
}
