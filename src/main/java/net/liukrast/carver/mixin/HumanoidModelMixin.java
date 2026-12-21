package net.liukrast.carver.mixin;

import net.liukrast.carver.client.model.SkiAnimation;
import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
    @Unique
    private boolean carver$skiPosed;

    @Inject(
            method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
            at = @At("HEAD")
    )
    private void carver$resetSkiPose(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if(!carver$skiPosed) return;
        carver$skiPosed = false;
        SkiAnimation.resetPose((HumanoidModel<?>) (Object) this);
    }

    @Inject(
            method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
            at = @At("TAIL")
    )
    private void carver$skiPose(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if(!(entity instanceof Player player)) return;
        if(!(((HumanoidModel<?>)(Object)this) instanceof PlayerModel<?> pm)) return;
        if(SkiAnimation.renderingFirstPersonHand) return;
        if(!SkiPhysics.state(player).isActive()) {
            if(SkiAnimation.flyingPose(pm, player)) carver$skiPosed = true;
            SkiAnimation.carryPose(pm, player);
            return;
        }

        SkiAnimation.setupAnim(pm, player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        carver$skiPosed = true;
    }
}
