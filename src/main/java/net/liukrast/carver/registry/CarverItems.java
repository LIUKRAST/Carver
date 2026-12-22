package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.world.item.SkisItem;
import net.liukrast.carver.world.item.SledItem;
import net.liukrast.carver.world.item.SnowGearItem;
import net.liukrast.carver.world.item.SnowboardItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public class CarverItems {
    private static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(CarverConstants.MOD_ID);

    public static final Map<CarverWood, DeferredItem<SkisItem>> SKIS = registerWoods("skis", wood -> new SkisItem(snowGear()));
    public static final Map<CarverWood, DeferredItem<SnowboardItem>> SNOWBOARDS = registerWoods("snowboard", wood -> new SnowboardItem(snowGear()));
    public static final Map<CarverWood, DeferredItem<SledItem>> SLEDS = registerWoods("sled", wood -> new SledItem(sled()));
    public static final Map<CarverWood, DeferredItem<BlockItem>> STANDS = registerWoods("stand", wood -> new BlockItem(CarverBlocks.STANDS.get(wood).get(), new Item.Properties()));

    private CarverItems() {}

    public static Item.Properties snowGear() {
        return new Item.Properties()
                .durability(SnowGearItem.DURABILITY)
                .component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
    }

    public static Item.Properties sled() {
        return new Item.Properties().stacksTo(1);
    }

    private static <T extends Item> Map<CarverWood, DeferredItem<T>> registerWoods(String name, Function<CarverWood, T> factory) {
        Map<CarverWood, DeferredItem<T>> items = new EnumMap<>(CarverWood.class);
        for(CarverWood wood : CarverWood.values()) items.put(wood, REGISTER.register(wood.name(name), () -> factory.apply(wood)));
        REGISTER.addAlias(CarverConstants.id(name), CarverConstants.id(CarverWood.DEFAULT.name(name)));
        return Collections.unmodifiableMap(items);
    }

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
