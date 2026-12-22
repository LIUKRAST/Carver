package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class CarverTags {
    public static final TagKey<Item> SKIS = item("skis");
    public static final TagKey<Item> SNOWBOARDS = item("snowboards");
    public static final TagKey<Item> SLEDS = item("sleds");
    public static final TagKey<Item> STANDS = item("stands");
    public static final TagKey<Block> STAND_BLOCKS = TagKey.create(Registries.BLOCK, CarverConstants.id("stands"));

    private CarverTags() {}

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM, CarverConstants.id(name));
    }
}
