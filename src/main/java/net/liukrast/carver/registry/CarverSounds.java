package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CarverSounds {
    private static final DeferredRegister<SoundEvent> REGISTER = DeferredRegister.create(Registries.SOUND_EVENT, CarverConstants.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SKI_GLIDE = register("ski.glide");
    public static final DeferredHolder<SoundEvent, SoundEvent> SKI_CARVE = register("ski.carve");
    public static final DeferredHolder<SoundEvent, SoundEvent> SKI_ICE = register("ski.ice");
    public static final DeferredHolder<SoundEvent, SoundEvent> SKI_BRAKE = register("ski.brake");
    public static final DeferredHolder<SoundEvent, SoundEvent> SKI_WIND = register("ski.wind");
    public static final DeferredHolder<SoundEvent, SoundEvent> SKI_PUSH = register("ski.push");
    public static final DeferredHolder<SoundEvent, SoundEvent> SKI_LAND = register("ski.land");
    public static final DeferredHolder<SoundEvent, SoundEvent> SKI_CRASH = register("ski.crash");

    private CarverSounds() {}

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return REGISTER.register(name, () -> SoundEvent.createVariableRangeEvent(CarverConstants.id(name)));
    }

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
