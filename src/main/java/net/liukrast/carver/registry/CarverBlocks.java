package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.world.level.block.StandBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CarverBlocks {
    private static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(CarverConstants.MOD_ID);

    public static final DeferredBlock<StandBlock> STAND = REGISTER.registerBlock("stand", StandBlock::new, BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2)
            .sound(SoundType.WOOD)
            .ignitedByLava()
            .noOcclusion());

    private CarverBlocks() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
