package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.world.item.SkisItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CarverItems {
    private static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(CarverConstants.MOD_ID);

    public static final DeferredItem<SkisItem> SKIS = REGISTER.register("skis", () -> new SkisItem(new Item.Properties()
            .durability(SkisItem.DURABILITY)
            .component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)));

    private CarverItems() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
