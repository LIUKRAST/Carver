package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.world.level.block.entity.StandBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CarverBlockEntityTypes {
    private static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CarverConstants.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StandBlockEntity>> STAND = REGISTER.register("stand", () -> BlockEntityType.Builder.of(StandBlockEntity::new, CarverBlocks.STANDS.values().stream().map(DeferredHolder::get).toArray(Block[]::new)).build(null));

    private CarverBlockEntityTypes() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
