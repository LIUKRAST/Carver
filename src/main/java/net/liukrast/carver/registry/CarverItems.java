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

public class CarverItems {
    private static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(CarverConstants.MOD_ID);

    public static final DeferredItem<SkisItem> SKIS = REGISTER.register("skis", () -> new SkisItem(new Item.Properties()
            .durability(SnowGearItem.DURABILITY)
            .component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)));

    public static final DeferredItem<SnowboardItem> SNOWBOARD = REGISTER.register("snowboard", () -> new SnowboardItem(new Item.Properties()
            .durability(SnowGearItem.DURABILITY)
            .component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)));

    public static final DeferredItem<SledItem> SLED = REGISTER.register("sled", () -> new SledItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<BlockItem> STAND = REGISTER.registerSimpleBlockItem(CarverBlocks.STAND);

    private CarverItems() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
