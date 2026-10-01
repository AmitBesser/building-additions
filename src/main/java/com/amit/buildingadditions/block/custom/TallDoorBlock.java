package com.amit.buildingadditions.block.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.function.BiConsumer;

public class TallDoorBlock extends Block {
    public static final EnumProperty<TripleBlockPart> TRIPE_BLOCK_HALF = EnumProperty.create("part", TripleBlockPart.class);


    public static final MapCodec<TallDoorBlock>  CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(BlockSetType.CODEC.fieldOf("block_set_type").forGetter(TallDoorBlock::type), propertiesCodec()).apply(i, TallDoorBlock::new)
    );
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<TripleBlockPart> PART= TRIPE_BLOCK_HALF;
    public static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Block.boxZ(16.0, 13.0, 16.0));
    private final BlockSetType type;


    @Override
    protected MapCodec<? extends Block> codec() {
        return  CODEC;
    }

    public TallDoorBlock(BlockSetType type, Properties properties) {
        super(properties);
        this.type = type;
        this.registerDefaultState(
                this.stateDefinition
                        .any()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(OPEN, false)
                        .setValue(HINGE, DoorHingeSide.LEFT)
                        .setValue(POWERED, false)
                        .setValue(PART, TripleBlockPart.LOWER)

        );
    }

    public BlockSetType type() {
        return this.type;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        Direction doorDirection = state.getValue(OPEN)
                ? (state.getValue(HINGE) == DoorHingeSide.RIGHT ? direction.getCounterClockWise() : direction.getClockWise())
                : direction;
        return SHAPES.get(doorDirection);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess ticks,
            BlockPos pos,
            Direction directionToNeighbour,
            BlockPos neighbourPos,
            BlockState neighbourState,
            RandomSource random
    ) {
        TripleBlockPart part = state.getValue(PART);

        // Update from side
        if (directionToNeighbour.getAxis() != Direction.Axis.Y) {
            return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        }

        switch (part) {
            case LOWER:
                if (directionToNeighbour == Direction.DOWN) {
                    // Block below changed
                    return !state.canSurvive(level, pos)
                            ? Blocks.AIR.defaultBlockState()
                            : super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
                } else if (directionToNeighbour == Direction.UP) {
                    // Block above changed
                    return neighbourState.getBlock() instanceof TallDoorBlock && neighbourState.getValue(PART) == TripleBlockPart.MIDDLE
                            ? neighbourState.setValue(PART, part)
                            : Blocks.AIR.defaultBlockState();
                }
                break;

            case MIDDLE:
                if (directionToNeighbour == Direction.DOWN) {
                    // Block below changed, must be lower part
                    return neighbourState.getBlock() instanceof TallDoorBlock && neighbourState.getValue(PART) == TripleBlockPart.LOWER
                            ? neighbourState.setValue(PART, part)
                            : Blocks.AIR.defaultBlockState();
                } else if (directionToNeighbour == Direction.UP) {
                    // Block above changed, must be upper part
                    return neighbourState.getBlock() instanceof TallDoorBlock && neighbourState.getValue(PART) == TripleBlockPart.UPPER
                            ? neighbourState.setValue(PART, part)
                            : Blocks.AIR.defaultBlockState();
                }
                break;

            case UPPER:
                if (directionToNeighbour == Direction.DOWN) {
                    // Block below changed, must be middle part
                    return neighbourState.getBlock() instanceof TallDoorBlock && neighbourState.getValue(PART) == TripleBlockPart.MIDDLE
                            ? neighbourState.setValue(PART, part)
                            : Blocks.AIR.defaultBlockState();
                } else if (directionToNeighbour == Direction.UP) {
                    // Block above changed, dont care
                    return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
                }
                break;
        }

        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> onHit) {
        if (explosion.canTriggerBlocks() && state.getValue(PART) == TripleBlockPart.LOWER && this.type.canOpenByWindCharge() && !state.getValue(POWERED)) {
            this.setOpen(null, level, state, pos, !this.isOpen(state));
        }

        super.onExplosionHit(state, level, pos, explosion, onHit);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && (player.isCreative() || !player.hasCorrectToolForDrops(state, level, pos))) {
            preventDropFromBottomPart(level, pos, state, player);
        }

        return super.playerWillDestroy(level, pos, state, player);
    }

    protected static void preventDropFromBottomPart(Level level, BlockPos pos, BlockState state, Player player) {
        TripleBlockPart part = state.getValue(PART);

        if (part != TripleBlockPart.LOWER) {
            BlockPos middlePos = part == TripleBlockPart.UPPER ? pos.below() : null;
            BlockPos bottomPos = part == TripleBlockPart.UPPER ? pos.below(2) : pos.below();

            BlockState middleState = middlePos != null ? level.getBlockState(middlePos) : null;
            BlockState bottomState = level.getBlockState(bottomPos);

            boolean isMiddleValid = middleState != null && middleState.is(state.getBlock()) && middleState.getValue(PART) == TripleBlockPart.MIDDLE;
            boolean isBottomValid = bottomState.is(state.getBlock()) && bottomState.getValue(PART) == TripleBlockPart.LOWER;

            if (isBottomValid) {
                BlockState bottomReplacement = bottomState.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                level.setBlock(bottomPos, bottomReplacement, 35);
                level.levelEvent(player, 2001, bottomPos, Block.getId(bottomState));
            }

            if (isMiddleValid) {
                BlockState middleReplacement = middleState.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                level.setBlock(middlePos, middleReplacement, 35);
                level.levelEvent(player, 2001, middlePos, Block.getId(middleState));
            }
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return switch (type) {
            case LAND, AIR -> state.getValue(OPEN);
            case WATER -> false;
        };
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() < level.getMaxY() && level.getBlockState(pos.above()).canBeReplaced(context) && level.getBlockState(pos.above().above()).canBeReplaced(context)) {
            boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
            return this.defaultBlockState()
                    .setValue(FACING, context.getHorizontalDirection())
                    .setValue(HINGE, this.getHinge(context))
                    .setValue(POWERED, powered)
                    .setValue(OPEN, powered)
                    .setValue(PART, TripleBlockPart.LOWER);
        } else {
            return null;
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack itemStack) {
        level.setBlockAndUpdate(pos.above(), state.setValue(PART, TripleBlockPart.MIDDLE));
        level.setBlockAndUpdate(pos.above().above(), state.setValue(PART, TripleBlockPart.UPPER));
    }

    private DoorHingeSide getHinge(BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction placeDirection = context.getHorizontalDirection();
        BlockPos abovePos = pos.above();
        Direction leftDirection = placeDirection.getCounterClockWise();
        BlockPos leftPos = pos.relative(leftDirection);
        BlockState leftState = level.getBlockState(leftPos);
        BlockPos leftAbovePos = abovePos.relative(leftDirection);
        BlockState leftAboveState = level.getBlockState(leftAbovePos);
        Direction rightDirection = placeDirection.getClockWise();
        BlockPos rightPos = pos.relative(rightDirection);
        BlockState rightState = level.getBlockState(rightPos);
        BlockPos rightAbovePos = abovePos.relative(rightDirection);
        BlockState rightAboveState = level.getBlockState(rightAbovePos);
        int solidBlockBalance = (leftState.isCollisionShapeFullBlock(level, leftPos) ? -1 : 0)
                + (leftAboveState.isCollisionShapeFullBlock(level, leftAbovePos) ? -1 : 0)
                + (rightState.isCollisionShapeFullBlock(level, rightPos) ? 1 : 0)
                + (rightAboveState.isCollisionShapeFullBlock(level, rightAbovePos) ? 1 : 0);
        boolean doorLeft = leftState.getBlock() instanceof TallDoorBlock && leftState.getValue(PART) == TripleBlockPart.LOWER;
        boolean doorRight = rightState.getBlock() instanceof TallDoorBlock && rightState.getValue(PART) == TripleBlockPart.LOWER;
        if ((!doorLeft || doorRight) && solidBlockBalance <= 0) {
            if ((!doorRight || doorLeft) && solidBlockBalance >= 0) {
                int stepX = placeDirection.getStepX();
                int stepZ = placeDirection.getStepZ();
                Vec3 clickLocation = context.getClickLocation();
                double clickX = clickLocation.x - pos.getX();
                double clickZ = clickLocation.z - pos.getZ();
                return (stepX >= 0 || !(clickZ < 0.5)) && (stepX <= 0 || !(clickZ > 0.5)) && (stepZ >= 0 || !(clickX > 0.5)) && (stepZ <= 0 || !(clickX < 0.5))
                        ? DoorHingeSide.LEFT
                        : DoorHingeSide.RIGHT;
            } else {
                return DoorHingeSide.LEFT;
            }
        } else {
            return DoorHingeSide.RIGHT;
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!this.type.canOpenByHand()) {
            return InteractionResult.PASS;
        }

        state = state.cycle(OPEN);
        level.setBlock(pos, state, 10);
        this.playSound(player, level, pos, state.getValue(OPEN));
        level.gameEvent(player, this.isOpen(state) ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.SUCCESS;
    }

    public boolean isOpen(BlockState state) {
        return state.getValue(OPEN);
    }

    public void setOpen(@Nullable Entity sourceEntity, Level level, BlockState state, BlockPos pos, boolean shouldOpen) {
        if (state.is(this) && state.getValue(OPEN) != shouldOpen) {
            level.setBlock(pos, state.setValue(OPEN, shouldOpen), 10);
            this.playSound(sourceEntity, level, pos, shouldOpen);
            level.gameEvent(sourceEntity, shouldOpen ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        TripleBlockPart part = state.getValue(PART);

        BlockPos bottomPos = switch (part) {
            case UPPER -> pos.below(2);
            case MIDDLE -> pos.below();
            case LOWER -> pos;
        };

        boolean signal = level.hasNeighborSignal(bottomPos)
                || level.hasNeighborSignal(bottomPos.above())
                || level.hasNeighborSignal(bottomPos.above().above());

        if (!this.defaultBlockState().is(block) && signal != state.getValue(POWERED)) {

            if (signal != state.getValue(OPEN)) {
                this.playSound(null, level, pos, signal);
                level.gameEvent(null, signal ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
            }
            level.setBlock(pos, state.setValue(POWERED, signal).setValue(OPEN, signal), 2);
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        return state.getValue(PART) == TripleBlockPart.LOWER ? belowState.isFaceSturdy(level, below, Direction.UP) : belowState.is(this);
    }

    private void playSound(@Nullable Entity entity, Level level, BlockPos pos, boolean open) {
        level.playSound(entity, pos, open ? this.type.doorOpen() : this.type.doorClose(), SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state : state.rotate(mirror.getRotation(state.getValue(FACING))).cycle(HINGE);
    }

    @Override
    protected long getSeed(BlockState state, BlockPos pos) {
        return Mth.getSeed(pos.getX(), pos.below(state.getValue(PART) == TripleBlockPart.LOWER ? 0 : 1).getY(), pos.getZ());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, FACING, OPEN, HINGE, POWERED);
    }


    public enum TripleBlockPart implements StringRepresentable {
        UPPER(3),
        MIDDLE(2),
        LOWER(1);

        private final int place;


        TripleBlockPart(int place) {
            this.place = place;
        }

        public int getPlace() {
            return place;
        }

        @Override
        public String toString() {
            return this.getSerializedName();
        }
        @Override
        public String getSerializedName() {
            return this == UPPER ? "upper" : this == MIDDLE ? "middle" : "lower";
        }

    }
}
