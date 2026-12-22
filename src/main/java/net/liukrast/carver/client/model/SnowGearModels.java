package net.liukrast.carver.client.model;

import net.liukrast.carver.world.item.SnowGearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class SnowGearModels {
    private record Entry(Class<? extends SnowGearItem> gear, Function<EntityModelSet, SnowGearModel> factory) {}

    private static final List<Entry> ENTRIES = new ArrayList<>();
    @Nullable
    private static Map<Class<?>, SnowGearModel> baked;

    private SnowGearModels() {}

    public static void register(Class<? extends SnowGearItem> gear, Function<EntityModelSet, SnowGearModel> factory) {
        ENTRIES.add(new Entry(gear, factory));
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
            Map<Class<?>, SnowGearModel> map = new HashMap<>();
            for(Entry entry : ENTRIES) map.put(entry.gear(), entry.factory().apply(models));
            baked = map;
        }
        return baked.get(stack.getItem().getClass());
    }
}
