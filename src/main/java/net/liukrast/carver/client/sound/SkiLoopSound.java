package net.liukrast.carver.client.sound;

import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/**
 * One looping layer of a skier's sound. Every tick it asks its {@link SkiSoundLayer} for the target volume and pitch
 * and moves towards them smoothly, following the player. It stops itself once silent for a while,
 * {@link SkiSoundManager} starts a new one when the layer becomes audible again.
 */
public class SkiLoopSound extends AbstractTickableSoundInstance {
    private static final float VOLUME_SMOOTHING = 0.25f;
    private static final float PITCH_SMOOTHING = 0.15f;
    private static final int SILENT_TICKS_BEFORE_STOP = 20;

    private final Player player;
    private final SkiSoundLayer layer;
    private int silentTicks;

    public SkiLoopSound(Player player, SkiSoundLayer layer) {
        super(layer.sound().get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.layer = layer;
        this.looping = true;
        this.delay = 0;
        this.volume = 0;
        this.pitch = layer.pitch(player, SkiPhysics.state(player), SkiSoundManager.context(player));
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public boolean canPlaySound() {
        return !player.isSilent();
    }

    @Override
    public void tick() {
        boolean alive = !player.isRemoved() && SkiPhysics.state(player).isActive();
        float target = 0;
        float targetPitch = pitch;
        if(alive) {
            var state = SkiPhysics.state(player);
            var ctx = SkiSoundManager.context(player);
            target = layer.volume(player, state, ctx) * SkiSoundManager.masterVolume();
            targetPitch = layer.pitch(player, state, ctx);
        }

        volume += (target - volume) * VOLUME_SMOOTHING;
        pitch += (targetPitch - pitch) * PITCH_SMOOTHING;
        x = player.getX();
        y = player.getY();
        z = player.getZ();

        if(target < 0.005f && volume < 0.01f) {
            volume = 0;
            if(!alive || ++silentTicks > SILENT_TICKS_BEFORE_STOP) stop();
        } else silentTicks = 0;
    }
}
