package net.liukrast.carver.registry;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Locale;

public enum CarverWood implements StringRepresentable {
    OAK(Blocks.OAK_PLANKS),
    SPRUCE(Blocks.SPRUCE_PLANKS),
    BIRCH(Blocks.BIRCH_PLANKS),
    JUNGLE(Blocks.JUNGLE_PLANKS),
    ACACIA(Blocks.ACACIA_PLANKS),
    DARK_OAK(Blocks.DARK_OAK_PLANKS),
    MANGROVE(Blocks.MANGROVE_PLANKS),
    CHERRY(Blocks.CHERRY_PLANKS),
    BAMBOO(Blocks.BAMBOO_PLANKS),
    CRIMSON(Blocks.CRIMSON_PLANKS),
    WARPED(Blocks.WARPED_PLANKS);

    public static final CarverWood DEFAULT = SPRUCE;

    private final Block planks;

    CarverWood(Block planks) {
        this.planks = planks;
    }

    public Block planks() {
        return planks;
    }

    public boolean isFlammable() {
        return this != CRIMSON && this != WARPED;
    }

    public String name(String suffix) {
        return getSerializedName() + "_" + suffix;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
