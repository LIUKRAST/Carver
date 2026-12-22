package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CarverCreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, CarverConstants.MOD_ID);

    static {
        REGISTER.register("main_tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + CarverConstants.MOD_ID))
                .icon(CarverItems.SKIS.get(CarverWood.DEFAULT).asItem()::getDefaultInstance)
                .displayItems((pars, out) -> {
                    CarverItems.SKIS.values().forEach(out::accept);
                    CarverItems.SNOWBOARDS.values().forEach(out::accept);
                    CarverItems.SLEDS.values().forEach(out::accept);
                    CarverItems.STANDS.values().forEach(out::accept);
                })
                .build());
    }

    private CarverCreativeModeTabs() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
