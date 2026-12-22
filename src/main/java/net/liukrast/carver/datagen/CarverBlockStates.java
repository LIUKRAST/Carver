package net.liukrast.carver.datagen;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.registry.CarverBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class CarverBlockStates extends BlockStateProvider {
    public CarverBlockStates(PackOutput output, ExistingFileHelper files) {
        super(output, CarverConstants.MOD_ID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        CarverBlocks.STANDS.values().forEach(stand -> {
            String name = stand.getId().getPath();
            var texture = modLoc("block/" + name);
            var model = models().withExistingParent(name, modLoc("block/template_stand")).texture("0", texture).texture("particle", texture);
            horizontalBlock(stand.get(), model);
            simpleBlockItem(stand.get(), model);
        });
    }
}
