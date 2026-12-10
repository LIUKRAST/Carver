package net.liukrast.carver.mixin;

import net.liukrast.carver.client.model.SkiAnimation;
import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    @Inject(method = "getRenderOffset(Lnet/minecraft/client/player/AbstractClientPlayer;F)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), cancellable = true)
    private void carver$noSkiCrouchOffset(AbstractClientPlayer player, float partialTicks, CallbackInfoReturnable<Vec3> cir) {
        if(SkiPhysics.state(player).isActive()) cir.setReturnValue(Vec3.ZERO);
    }
}
