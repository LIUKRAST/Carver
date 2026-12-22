package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.system.NonnullDefault;

public final class GearBuffers {
    private static final float ITEM_GLINT_SCALE = 1 / 32f;

    private GearBuffers() {}

    public static VertexConsumer worn(ItemStack gear, RenderType type, MultiBufferSource buffer) {
        return ItemRenderer.getFoilBufferDirect(buffer, type, false, gear.hasFoil());
    }

    public static VertexConsumer item(ItemStack gear, RenderType type, MultiBufferSource buffer) {
        if(!gear.hasFoil()) return buffer.getBuffer(type);
        return VertexMultiConsumer.create(new ScaledUv(buffer.getBuffer(RenderType.glint()), ITEM_GLINT_SCALE), buffer.getBuffer(type));
    }

    @NonnullDefault
    private record ScaledUv(VertexConsumer delegate, float scale) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            delegate.setColor(red, green, blue, alpha);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u * scale, v * scale);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }
    }
}
