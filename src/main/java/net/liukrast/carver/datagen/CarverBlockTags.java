package net.liukrast.carver.datagen;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.registry.CarverBlocks;
import net.liukrast.carver.registry.CarverTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.lwjgl.system.NonnullDefault;

import java.util.concurrent.CompletableFuture;

@NonnullDefault
public class CarverBlockTags extends BlockTagsProvider {
    public CarverBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper files) {
        super(output, registries, CarverConstants.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        CarverBlocks.STANDS.values().forEach(stand -> tag(CarverTags.STAND_BLOCKS).add(stand.get()));
        tag(BlockTags.MINEABLE_WITH_AXE).addTag(CarverTags.STAND_BLOCKS);
    }
}
