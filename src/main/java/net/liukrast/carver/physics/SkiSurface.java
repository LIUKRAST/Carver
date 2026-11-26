package net.liukrast.carver.physics;

import net.liukrast.carver.CarverConfig;
import net.liukrast.carver.CarverConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ModConfigSpec;

public enum SkiSurface {
    SNOW(CarverConfig.SNOW_FRICTION, CarverConfig.SNOW_GRIP, CarverConfig.SNOW_EDGE_HOLD, CarverConfig.SNOW_WEAR),
    ICE(CarverConfig.ICE_FRICTION, CarverConfig.ICE_GRIP, CarverConfig.ICE_EDGE_HOLD, CarverConfig.ICE_WEAR),
    GROUND(CarverConfig.GROUND_FRICTION, CarverConfig.GROUND_GRIP, CarverConfig.GROUND_EDGE_HOLD, CarverConfig.GROUND_WEAR);

    public static final TagKey<Block> SKI_SNOW = TagKey.create(Registries.BLOCK, CarverConstants.id("ski_snow"));
    public static final TagKey<Block> SKI_ICE = TagKey.create(Registries.BLOCK, CarverConstants.id("ski_ice"));
    public static final TagKey<Block> SKI_ABRASIVE = TagKey.create(Registries.BLOCK, CarverConstants.id("ski_abrasive"));
    public static final TagKey<Block> SOFT_CRASH = TagKey.create(Registries.BLOCK, CarverConstants.id("soft_crash"));

    private final ModConfigSpec.DoubleValue friction;
    private final ModConfigSpec.DoubleValue grip;
    private final ModConfigSpec.DoubleValue edgeHold;
    private final ModConfigSpec.DoubleValue wear;

    SkiSurface(ModConfigSpec.DoubleValue friction, ModConfigSpec.DoubleValue grip, ModConfigSpec.DoubleValue edgeHold, ModConfigSpec.DoubleValue wear) {
        this.friction = friction;
        this.grip = grip;
        this.edgeHold = edgeHold;
        this.wear = wear;
    }

    public double wear() {
        return wear.get();
    }

    public double friction() {
        return friction.get();
    }

    public double grip() {
        return grip.get();
    }

    public double edgeHold() {
        return edgeHold.get();
    }

    public static SkiSurface at(Entity entity) {
        var level = entity.level();
        SkiSurface feet = of(level.getBlockState(BlockPos.containing(entity.getX(), entity.getY() + 0.01, entity.getZ())));
        if(feet != GROUND) return feet;
        return of(level.getBlockState(entity.getOnPos()));
    }

    public static SkiSurface of(BlockState state) {
        if(state.is(SKI_ICE)) return ICE;
        if(state.is(SKI_SNOW)) return SNOW;
        return GROUND;
    }
}
