package net.liukrast.carver.compat.everycomp;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.registry.CarverBlockEntityTypes;
import net.liukrast.carver.registry.CarverBlocks;
import net.liukrast.carver.registry.CarverItems;
import net.liukrast.carver.registry.CarverTags;
import net.liukrast.carver.registry.CarverWood;
import net.liukrast.carver.world.item.SkisItem;
import net.liukrast.carver.world.item.SledItem;
import net.liukrast.carver.world.item.SnowboardItem;
import net.liukrast.carver.world.level.block.StandBlock;
import net.liukrast.compat.Compat;
import net.mehvahdjukaar.every_compat.api.EveryCompatAPI;
import net.mehvahdjukaar.every_compat.api.ItemOnlyEntrySet;
import net.mehvahdjukaar.every_compat.api.PaletteStrategies;
import net.mehvahdjukaar.every_compat.api.SimpleEntrySet;
import net.mehvahdjukaar.every_compat.api.SimpleModule;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Map;
import java.util.function.Supplier;

@Compat("everycomp")
public class EveryCompCompat extends SimpleModule {
    private static final ResourceKey<CreativeModeTab> TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, CarverConstants.id("main_tab"));

    public EveryCompCompat() {
        super(CarverConstants.MOD_ID, "cv", CarverConstants.MOD_ID);
        gear("skis", CarverItems.SKIS, () -> new SkisItem(CarverItems.snowGear()), CarverTags.SKIS);
        gear("snowboard", CarverItems.SNOWBOARDS, () -> new SnowboardItem(CarverItems.snowGear()), CarverTags.SNOWBOARDS);
        gear("sled", CarverItems.SLEDS, () -> new SledItem(CarverItems.sled()), CarverTags.SLEDS);
        addEntry(SimpleEntrySet.builder(WoodType.class, "stand",
                        CarverBlocks.STANDS.get(CarverWood.DEFAULT), () -> VanillaWoodTypes.SPRUCE,
                        wood -> new StandBlock(Utils.copyPropertySafe(wood.planks).noOcclusion()))
                .addTexture(modRes("block/spruce_stand"), PaletteStrategies.PLANKS_STANDARD)
                .addTile(CarverBlockEntityTypes.STAND)
                .addTag(CarverTags.STAND_BLOCKS, Registries.BLOCK)
                .addTag(CarverTags.STANDS, Registries.ITEM)
                .setTabKey(TAB)
                .defaultRecipe()
                .build());
        EveryCompatAPI.registerModule(this);
    }

    private <T extends Item> void gear(String name, Map<CarverWood, DeferredItem<T>> items, Supplier<T> factory, TagKey<Item> tag) {
        String texture = "entity/" + CarverWood.DEFAULT.name(name);
        addEntry(ItemOnlyEntrySet.builder(WoodType.class, name, items.get(CarverWood.DEFAULT), () -> VanillaWoodTypes.SPRUCE, wood -> factory.get())
                .addTextureM(modRes(texture), modRes(texture + "_m"), PaletteStrategies.PLANKS_STANDARD)
                .addTag(tag, Registries.ITEM)
                .setTabKey(TAB)
                .defaultRecipe()
                .build());
    }
}
