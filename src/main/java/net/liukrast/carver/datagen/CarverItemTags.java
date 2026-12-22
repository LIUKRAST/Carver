package net.liukrast.carver.datagen;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.registry.CarverItems;
import net.liukrast.carver.registry.CarverTags;
import net.liukrast.carver.registry.CarverWood;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;
import org.lwjgl.system.NonnullDefault;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@NonnullDefault
public class CarverItemTags extends ItemTagsProvider {
    public CarverItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, CompletableFuture<TagLookup<Block>> blockTags, ExistingFileHelper files) {
        super(output, registries, blockTags, CarverConstants.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        woods(CarverTags.SKIS, CarverItems.SKIS);
        woods(CarverTags.SNOWBOARDS, CarverItems.SNOWBOARDS);
        woods(CarverTags.SLEDS, CarverItems.SLEDS);
        woods(CarverTags.STANDS, CarverItems.STANDS);
        tag(ItemTags.DURABILITY_ENCHANTABLE).addTag(CarverTags.SKIS).addTag(CarverTags.SNOWBOARDS);
    }

    private <T extends Item> void woods(TagKey<Item> tag, Map<CarverWood, DeferredItem<T>> items) {
        items.forEach((wood, item) -> {
            tag(tag).add(item.get());
            if(!wood.isFlammable()) tag(ItemTags.NON_FLAMMABLE_WOOD).add(item.get());
        });
    }
}
