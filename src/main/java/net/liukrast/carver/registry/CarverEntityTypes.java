package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.world.entity.SledEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CarverEntityTypes {
    private static final DeferredRegister<EntityType<?>> REGISTER = DeferredRegister.create(Registries.ENTITY_TYPE, CarverConstants.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SledEntity>> SLED = REGISTER.register("sled", () -> EntityType.Builder.<SledEntity>of(SledEntity::new, MobCategory.MISC)
            .sized(0.9f, 0.5f)
            .passengerAttachments(0.425f)
            .clientTrackingRange(10)
            .build(CarverConstants.id("sled").toString()));

    private CarverEntityTypes() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
