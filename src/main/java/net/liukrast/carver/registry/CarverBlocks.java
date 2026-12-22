package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.world.level.block.StandBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class CarverBlocks {
    private static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(CarverConstants.MOD_ID);

    public static final Map<CarverWood, DeferredBlock<StandBlock>> STANDS = registerStands();

    private CarverBlocks() {}

    private static Map<CarverWood, DeferredBlock<StandBlock>> registerStands() {
        Map<CarverWood, DeferredBlock<StandBlock>> stands = new EnumMap<>(CarverWood.class);
        for(CarverWood wood : CarverWood.values())
            stands.put(wood, REGISTER.register(wood.name("stand"), () -> new StandBlock(BlockBehaviour.Properties.ofFullCopy(wood.planks()).noOcclusion())));
        REGISTER.addAlias(CarverConstants.id("stand"), CarverConstants.id(CarverWood.DEFAULT.name("stand")));
        return Collections.unmodifiableMap(stands);
    }

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
