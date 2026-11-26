package net.liukrast.carver.client.sound;

import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.physics.SkiState;
import net.liukrast.carver.physics.SkiSurface;
import net.liukrast.carver.registry.CarverSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.function.Supplier;

/**
 * The looping layers of the skiing sound and how loud each one is. Volumes are 0..1 before the config multiplier.
 * Speeds are in blocks per tick (max speed is 1.8 by default).
 */
public enum SkiSoundLayer {
    /** Soft continuous slide on snow (quieter on bare ground), ducked a bit while carving. */
    GLIDE(CarverSounds.SKI_GLIDE) {
        @Override
        float volume(Player player, SkiState state, SkiSoundManager.Context ctx) {
            if(!ctx.grounded() || ctx.surface() == SkiSurface.ICE) return 0;
            float v = speedFactor(ctx.speed(), 0.8f) * (1 - 0.4f * ctx.carve());
            return ctx.surface() == SkiSurface.GROUND ? v * 0.5f : v;
        }

        @Override
        float pitch(Player player, SkiState state, SkiSoundManager.Context ctx) {
            return 0.85f + 0.35f * speedFactor(ctx.speed(), 1.2f);
        }
    },
    /** Edges biting into the snow in a turn. */
    CARVE(CarverSounds.SKI_CARVE) {
        @Override
        float volume(Player player, SkiState state, SkiSoundManager.Context ctx) {
            if(!ctx.grounded() || ctx.surface() != SkiSurface.SNOW) return 0;
            return ctx.carve() * speedFactor(ctx.speed(), 0.6f);
        }

        @Override
        float pitch(Player player, SkiState state, SkiSoundManager.Context ctx) {
            return 0.9f + 0.2f * speedFactor(ctx.speed(), 1.2f);
        }
    },
    /** Harder, brighter slide on ice. */
    ICE(CarverSounds.SKI_ICE) {
        @Override
        float volume(Player player, SkiState state, SkiSoundManager.Context ctx) {
            if(!ctx.grounded() || ctx.surface() != SkiSurface.ICE) return 0;
            return speedFactor(ctx.speed(), 0.8f);
        }

        @Override
        float pitch(Player player, SkiState state, SkiSoundManager.Context ctx) {
            return 0.9f + 0.3f * speedFactor(ctx.speed(), 1.2f);
        }
    },
    /** Side stop at full volume, snowplow softer. Fades out as the skier stops. */
    BRAKE(CarverSounds.SKI_BRAKE) {
        @Override
        float volume(Player player, SkiState state, SkiSoundManager.Context ctx) {
            if(!ctx.grounded() || ctx.surface() == SkiSurface.GROUND) return 0;
            float amount = Math.max(Mth.abs(state.getSideAnim(1)), 0.6f * state.getPlowAnim(1));
            return amount * speedFactor(ctx.speed(), 0.3f);
        }

        @Override
        float pitch(Player player, SkiState state, SkiSoundManager.Context ctx) {
            return 0.9f + 0.2f * speedFactor(ctx.speed(), 0.8f);
        }
    },
    /** Wind in the ears at high speed, only the local player hears their own. */
    WIND(CarverSounds.SKI_WIND) {
        @Override
        float volume(Player player, SkiState state, SkiSoundManager.Context ctx) {
            if(player != Minecraft.getInstance().player || !CarverClientConfig.WIND_SOUND.get()) return 0;
            return 0.6f * Mth.clamp((ctx.speed() - 0.6f) / 1.0f, 0, 1);
        }

        @Override
        float pitch(Player player, SkiState state, SkiSoundManager.Context ctx) {
            return 0.8f + 0.4f * Mth.clamp((ctx.speed() - 0.6f) / 1.0f, 0, 1);
        }
    };

    private final Supplier<SoundEvent> sound;

    SkiSoundLayer(Supplier<SoundEvent> sound) {
        this.sound = sound;
    }

    public Supplier<SoundEvent> sound() {
        return sound;
    }

    abstract float volume(Player player, SkiState state, SkiSoundManager.Context ctx);

    abstract float pitch(Player player, SkiState state, SkiSoundManager.Context ctx);

    static float speedFactor(float speed, float full) {
        return Mth.clamp(speed / full, 0, 1);
    }
}
