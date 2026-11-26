package net.liukrast.carver.mixin;

import net.liukrast.carver.client.model.SkiAnimation;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {

    @Inject(method = "renderHand", at = @At("HEAD"))
    private void carver$beginHand(CallbackInfo ci) {
        SkiAnimation.renderingFirstPersonHand = true;
    }

    @Inject(method = "renderHand", at = @At("RETURN"))
    private void carver$endHand(CallbackInfo ci) {
        SkiAnimation.renderingFirstPersonHand = false;
    }
}
