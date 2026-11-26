package net.liukrast.carver.mixin;

import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void skiTravel(Vec3 travelVector, CallbackInfo ci) {
        if(SkiPhysics.travel((Player) (Object) this)) ci.cancel();
    }

    /** No vanilla footsteps on skis (vibrations are kept): the ski sounds replace them. */
    @Inject(method = "getMovementEmission", at = @At("HEAD"), cancellable = true)
    private void skiMovementEmission(CallbackInfoReturnable<Entity.MovementEmission> cir) {
        if(SkiPhysics.isSkiing((Player) (Object) this)) cir.setReturnValue(Entity.MovementEmission.EVENTS);
    }

    @Inject(method = "isStayingOnGroundSurface", at = @At("HEAD"), cancellable = true)
    private void skiStayOnGround(CallbackInfoReturnable<Boolean> cir) {
        if(SkiPhysics.isSkiing((Player) (Object) this)) cir.setReturnValue(false);
    }
}
