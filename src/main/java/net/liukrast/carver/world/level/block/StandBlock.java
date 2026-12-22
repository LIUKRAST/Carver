package net.liukrast.carver.world.level.block;

import com.mojang.serialization.MapCodec;
import net.liukrast.carver.world.item.SnowGearItem;
import net.liukrast.carver.world.level.block.entity.StandBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.lwjgl.system.NonnullDefault;

@NonnullDefault
public class StandBlock extends BaseEntityBlock {
    public static final MapCodec<StandBlock> CODEC = simpleCodec(StandBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public static final float SLOT_WIDTH = 4;

    private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 4, 16, 24, 16);
    private static final VoxelShape SHAPE_SOUTH = Block.box(0, 0, 0, 16, 24, 12);
    private static final VoxelShape SHAPE_WEST = Block.box(4, 0, 0, 16, 24, 16);
    private static final VoxelShape SHAPE_EAST = Block.box(0, 0, 0, 12, 24, 16);

    public StandBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<StandBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch(state.getValue(FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StandBlockEntity(pos, state);
    }

    private static int targetSlot(BlockState state, BlockPos pos, BlockHitResult hit) {
        Direction right = state.getValue(FACING).getClockWise();
        Vec3 offset = hit.getLocation().subtract(Vec3.atCenterOf(pos));
        double across = (offset.x * right.getStepX() + offset.z * right.getStepZ()) * 16 / SLOT_WIDTH;
        return Mth.clamp(Mth.floor(across + StandBlockEntity.SLOTS / 2f), 0, StandBlockEntity.SLOTS - 1);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if(!(stack.getItem() instanceof SnowGearItem) || !(level.getBlockEntity(pos) instanceof StandBlockEntity stand))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        int slot = stand.findSlot(targetSlot(state, pos, hit), true);
        if(slot == -1) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(!level.isClientSide) {
            stand.setItem(slot, stack.consumeAndReturn(1, player));
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1, 1);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if(!(level.getBlockEntity(pos) instanceof StandBlockEntity stand)) return InteractionResult.PASS;
        int slot = stand.findSlot(targetSlot(state, pos, hit), false);
        if(slot == -1) return InteractionResult.PASS;
        if(!level.isClientSide) {
            ItemStack gear = stand.getItem(slot);
            stand.setItem(slot, ItemStack.EMPTY);
            if(player.getMainHandItem().isEmpty()) player.setItemInHand(InteractionHand.MAIN_HAND, gear);
            else if(!player.addItem(gear)) player.drop(gear, false);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1, 1);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if(!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof StandBlockEntity stand)
            Containers.dropContents(level, pos, stand.getItems());
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
