package net.liukrast.carver.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class SnowGearModels {
    private record Entry(ItemLike item, Function<EntityModelSet, SnowGearModel> factory) {}

    private static final List<Entry> ENTRIES = new ArrayList<>();
    @Nullable
    private static Map<Item, SnowGearModel> baked;

    private SnowGearModels() {}

    public static void register(ItemLike item, Function<EntityModelSet, SnowGearModel> factory) {
        ENTRIES.add(new Entry(item, factory));
        baked = null;
    }

    public static void clear() {
        baked = null;
    }

    @Nullable
    public static SnowGearModel get(ItemStack stack) {
        if(stack.isEmpty()) return null;
        if(baked == null) {
            EntityModelSet models = Minecraft.getInstance().getEntityModels();
            Map<Item, SnowGearModel> map = new HashMap<>();
            for(Entry entry : ENTRIES) map.put(entry.item().asItem(), entry.factory().apply(models));
            baked = map;
        }
        return baked.get(stack.getItem());
    }
}
