package net.liukrast.carver.datagen;

import net.liukrast.carver.registry.CarverBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import org.lwjgl.system.NonnullDefault;

import java.util.Set;

@NonnullDefault
public class CarverBlockLoot extends BlockLootSubProvider {
    public CarverBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.DEFAULT_FLAGS, registries);
    }

    @Override
    protected void generate() {
        getKnownBlocks().forEach(this::dropSelf);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return CarverBlocks.STANDS.values().stream().map(stand -> (Block) stand.get()).toList();
    }
}
