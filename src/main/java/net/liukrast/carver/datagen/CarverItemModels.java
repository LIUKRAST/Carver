package net.liukrast.carver.datagen;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.registry.CarverItems;
import net.liukrast.carver.registry.CarverWood;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Map;

public class CarverItemModels extends ItemModelProvider {
    public CarverItemModels(PackOutput output, ExistingFileHelper files) {
        super(output, CarverConstants.MOD_ID, files);
    }

    @Override
    protected void registerModels() {
        gear(CarverItems.SKIS, "template_skis");
        gear(CarverItems.SNOWBOARDS, "template_snowboard");
        gear(CarverItems.SLEDS, "template_sled");
    }

    private <T extends Item> void gear(Map<CarverWood, DeferredItem<T>> items, String template) {
        items.forEach((wood, item) -> withExistingParent(item.getId().getPath(), modLoc("item/" + template))
                .texture("particle", mcLoc("block/" + wood.name("planks"))));
    }
}
