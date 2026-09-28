package com.amit.buildingadditions.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

public class TrimBlock extends Block {
    public static final MapCodec<TrimBlock> CODEC = simpleCodec(TrimBlock::new);
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION
            .entrySet()
            .stream()
            .filter(e -> e.getKey() != Direction.DOWN && e.getKey() != Direction.UP)
            .collect(Util.toMap());
    private final Function<BlockState, VoxelShape> shapes;

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    public TrimBlock(Properties properties) {
        super(properties);
        this.shapes = this.makeShapes();
        this.registerDefaultState(
                this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false)
        );
    }

    private Function<BlockState, VoxelShape> makeShapes() {
        Map<Direction, VoxelShape> shapes = Shapes.rotateAll(Block.box(0, 13, 0, 16, 16, 3));
        return this.getShapeForEachState(state -> {
            VoxelShape shape = Shapes.empty();

            for (Map.Entry<Direction, BooleanProperty> entry : PROPERTY_BY_DIRECTION.entrySet()) {
                if (state.getValue(entry.getValue())) {
                    shape = Shapes.or(shape, shapes.get(entry.getKey()));
                }
            }

            return shape.isEmpty() ? Shapes.block() : shape;
        });
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return context.getItemInHand().is(this.asItem()) && this.countFaces(state) < PROPERTY_BY_DIRECTION.size();
    }

    private int countFaces(BlockState blockState) {
        int count = 0;

        for (BooleanProperty property : PROPERTY_BY_DIRECTION.values()) {
            if (blockState.getValue(property)) {
                count++;
            }
        }

        return count;
    }


    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.apply(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState clickedState = context.getLevel().getBlockState(context.getClickedPos());
        boolean clickedTrim = clickedState.is(this);
        BlockState result = clickedTrim ? clickedState : this.defaultBlockState();

        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction != Direction.DOWN && direction != Direction.UP) {
                BooleanProperty face = getPropertyForFace(direction);
                boolean faceOccupied = clickedTrim && clickedState.getValue(face);
                if (!faceOccupied) {
                    return result.setValue(face, true);
                }
            }
        }

        return clickedTrim ? result : null;
    }

    public static BooleanProperty getPropertyForFace(Direction direction) {
        return PROPERTY_BY_DIRECTION.get(direction);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack toolStack, boolean willHarvest, FluidState fluid) {
        if (this.countFaces(state) == 1) {
            return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
        }
        else {
            Vec3 eyePos = player.getEyePosition();
            Vec3 endPos = eyePos.add(player.getViewVector(1.0F).scale(player.blockInteractionRange()));
            for (Direction direction : getTargetedDirections(player.level().clip(
                    new ClipContext(
                            eyePos,
                            endPos,
                            ClipContext.Block.OUTLINE,
                            ClipContext.Fluid.NONE,
                            player
                    )
            ))) {
                boolean faceOccupied = state.getValue(getPropertyForFace(direction));
                if (faceOccupied) {
                    level.setBlock(pos, state.setValue(getPropertyForFace(direction), false), UPDATE_CLIENTS);
                    if (!player.gameMode().isCreative())
                        dropBlockLootWithoutDestroying(level, pos, state, toolStack, player);
                    return false;
                }
            }

        }
        return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
    }

    private static List<Direction> getTargetedDirections(BlockHitResult hitResult) {
        BlockPos blockPos = hitResult.getBlockPos();
        Vec3 hitLocation = hitResult.getLocation();

        double relX = hitLocation.x - blockPos.getX();
        double relZ = hitLocation.z - blockPos.getZ();

        return getClosestEdges(relX, relZ);
    }

    private static List<Direction> getClosestEdges(double relX, double relZ) {
        record EdgeDistance(Direction direction, double distance) {}

        return Stream.of(
                        new EdgeDistance(Direction.NORTH, relZ),
                        new EdgeDistance(Direction.SOUTH, 1.0 - relZ),
                        new EdgeDistance(Direction.WEST, relX),
                        new EdgeDistance(Direction.EAST, 1.0 - relX)
                )
                .sorted(Comparator.comparingDouble(EdgeDistance::distance))
                .map(EdgeDistance::direction)
                .toList();
    }


    private static void dropBlockLootWithoutDestroying(
            Level level,
            BlockPos pos,
            BlockState state,
            ItemStack tool,
            @Nullable Entity entity
    ) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);

        LootParams.Builder paramsBuilder = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, tool)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity);

        if (entity != null) {
            paramsBuilder.withParameter(LootContextParams.THIS_ENTITY, entity);
        }

        List<ItemStack> drops = state.getDrops(paramsBuilder);

        for (ItemStack drop : drops) {
            Block.popResource(serverLevel, pos, drop);
        }
    }
}
