package net.liukrast.carver.mixin;

import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.client.renderer.SkiBodyTransform;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiState;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    public abstract Vec3 getPosition();

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot, float roll);

    @Shadow
    public abstract Quaternionf rotation();

    @Inject(method = "setup", at = @At("TAIL"))
    private void skiSmoothing(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        if(!(entity instanceof Player player)) return;
        var state = SkiPhysics.state(player);
        if(!state.isActive()) return;
        Vec3 pos = getPosition();
        setPosition(pos.x, pos.y + state.getVisualOffset(partialTick), pos.z);
        if(!detached && CarverClientConfig.TRICK_CAMERA.get()) carver$followTrick(player, state, partialTick);
    }

    @Unique
    private void carver$followTrick(Player player, SkiState state, float partialTick) {
        float flip = state.getCameraFlip(partialTick);
        float spin = state.getCameraSpin(partialTick);
        if(flip == 0 && spin == 0) return;
        Quaternionf trick = SkiBodyTransform.trickRotation(flip, spin, state.getHeading(partialTick) * Mth.DEG_TO_RAD);

        Vec3 pivot = player.getPosition(partialTick).add(0, state.getVisualOffset(partialTick) + SkiBodyTransform.TRICK_PIVOT, 0);
        Vector3f eye = trick.transform(getPosition().subtract(pivot).toVector3f());
        setPosition(pivot.x + eye.x, pivot.y + eye.y, pivot.z + eye.z);

        Vector3f angles = trick.mul(rotation()).getEulerAnglesYXZ(new Vector3f());
        setRotation(180 - angles.y * Mth.RAD_TO_DEG, -angles.x * Mth.RAD_TO_DEG, -angles.z * Mth.RAD_TO_DEG);
    }
}
