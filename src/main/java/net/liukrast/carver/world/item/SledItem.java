package net.liukrast.carver.world.item;

import net.liukrast.carver.registry.CarverEntityTypes;
import net.liukrast.carver.world.entity.SledEntity;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.system.NonnullDefault;

@NonnullDefault
public class SledItem extends Item {
    public SledItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if(hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(stack);

        var pos = hit.getLocation();
        SledEntity sled = new SledEntity(CarverEntityTypes.SLED.get(), level, pos.x, pos.y, pos.z);
        sled.setItem(this);
        sled.setYRot(player.getYRot());
        if(!level.noCollision(sled, sled.getBoundingBox())) return InteractionResultHolder.fail(stack);
        if(!level.isClientSide) {
            level.addFreshEntity(sled);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
            stack.consume(1, player);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
