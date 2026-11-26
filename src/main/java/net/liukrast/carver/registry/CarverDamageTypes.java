package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class CarverDamageTypes {
    public static final ResourceKey<DamageType> SKI_CRASH = ResourceKey.create(Registries.DAMAGE_TYPE, CarverConstants.id("ski_crash"));

    private CarverDamageTypes() {}
}
