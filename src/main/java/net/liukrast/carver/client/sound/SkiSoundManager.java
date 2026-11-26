package net.liukrast.carver.client.sound;

import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiSurface;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Starts the looping ski sounds of every skiing player nearby (the local one included) when a layer becomes audible.
 * The loops then drive themselves, see {@link SkiLoopSound}. Layers whose sound event has no definition in
 * sounds.json are skipped, so a missing sound is silent instead of spamming the log.
 */
public final class SkiSoundManager {
    private static final double RANGE = 48;
    private static final float AUDIBLE = 0.01f;

    private static final Map<Integer, EnumMap<SkiSoundLayer, SkiLoopSound>> LOOPS = new HashMap<>();

    private SkiSoundManager() {}

    /** What the layers need to know about a skier this tick. */
    public record Context(float speed, boolean grounded, SkiSurface surface, float carve) {}

    public static Context context(Player player) {
        var state = SkiPhysics.state(player);
        float carve = state.isSideBraking() ? 0 : Mth.clamp((Mth.abs(state.getTurnAnim(1)) - 0.15f) / 0.85f, 0, 1);
        return new Context(state.getSpeed(), player.onGround(), SkiSurface.at(player), carve);
    }

    public static float masterVolume() {
        return CarverClientConfig.SKI_VOLUME.get().floatValue();
    }

    public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if(mc.level == null) {
            LOOPS.clear();
            return;
        }
        if(mc.isPaused()) return;

        var sounds = mc.getSoundManager();
        LOOPS.values().forEach(layers -> layers.values().removeIf(sound -> sound.isStopped() || !sounds.isActive(sound)));
        LOOPS.values().removeIf(Map::isEmpty);
        if(masterVolume() <= 0) return;

        var camera = mc.gameRenderer.getMainCamera().getPosition();
        for(Player player : mc.level.players()) {
            var state = SkiPhysics.state(player);
            if(!state.isActive() || player.distanceToSqr(camera) > RANGE * RANGE) continue;
            Context ctx = context(player);
            for(SkiSoundLayer layer : SkiSoundLayer.values()) {
                var playing = LOOPS.get(player.getId());
                if(playing != null && playing.containsKey(layer)) continue;
                if(layer.volume(player, state, ctx) < AUDIBLE) continue;
                if(sounds.getSoundEvent(layer.sound().get().getLocation()) == null) continue;
                SkiLoopSound sound = new SkiLoopSound(player, layer);
                sounds.play(sound);
                LOOPS.computeIfAbsent(player.getId(), id -> new EnumMap<>(SkiSoundLayer.class)).put(layer, sound);
            }
        }
    }
}
