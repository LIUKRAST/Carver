package net.liukrast.carver.mixin;

import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.world.entity.SledEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PowderSnowBlock.class)
public class PowderSnowBlockMixin {

    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void carver$holdSnowGear(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        if(!(context instanceof EntityCollisionContext entityContext)) return;
        Entity entity = entityContext.getEntity();
        boolean floats = entity instanceof SledEntity || entity instanceof Player player && SkiPhysics.isWearingSkis(player);
        if(floats && entity.getY() > pos.getY() - 1.0E-5) cir.setReturnValue(Shapes.block());
    }

    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void carver$keepSledRidersOut(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
        if(entity.getVehicle() instanceof SledEntity) ci.cancel();
    }
}
