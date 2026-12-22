package net.liukrast.carver.physics;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class SkiFrost {
    private static final double MARGIN = 0.3;

    private SkiFrost() {}

    public static boolean hasFrostWalker(Player player) {
        return player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.FROST_WALKER)
                .map(enchantment -> player.getItemBySlot(EquipmentSlot.FEET).getEnchantmentLevel(enchantment) > 0)
                .orElse(false);
    }

    public static void freezePath(Player player, Vec3 motion) {
        if(!hasFrostWalker(player)) return;
        var level = player.level();
        var path = player.getBoundingBox().expandTowards(motion.x, 0, motion.z).inflate(MARGIN, 0, MARGIN);
        int y = player.blockPosition().getY() - 1;
        var ice = Blocks.FROSTED_ICE.defaultBlockState();
        for(BlockPos pos : BlockPos.betweenClosed(Mth.floor(path.minX), y, Mth.floor(path.minZ), Mth.floor(path.maxX), y, Mth.floor(path.maxZ))) {
            if(!level.getBlockState(pos).is(Blocks.WATER) || !level.getFluidState(pos).is(Fluids.WATER)) continue;
            if(!level.getBlockState(pos.above()).isAir() || !level.isUnobstructed(ice, pos, CollisionContext.empty())) continue;
            level.setBlockAndUpdate(pos.immutable(), ice);
        }
    }
}
