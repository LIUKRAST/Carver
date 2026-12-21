package net.liukrast.carver.compat.emf;

import net.liukrast.carver.client.model.SkiAnimation;
import net.liukrast.compat.Compat;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import traben.entity_model_features.EMFAnimationApi;

@Compat(value = "entity_model_features", dist = Dist.CLIENT)
public class EMFCompat {
    public EMFCompat() {
        try {
            EMFAnimationApi.registerPauseCondition(entity -> entity instanceof Player player && SkiAnimation.posesPlayer(player));
        } catch(Exception e) {
            throw new IllegalStateException("Failed to register the Carver pause condition with Entity Model Features", e);
        }
    }
}
