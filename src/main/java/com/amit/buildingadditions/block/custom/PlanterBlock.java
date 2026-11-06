package com.amit.buildingadditions.block.custom;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Map;

public class PlanterBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<PlanterBlock> CODEC = simpleCodec(PlanterBlock::new);
    public static final IntegerProperty AMOUNT = IntegerProperty.create("flowers", 0, 3);
    public Block potted;

    public static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(
            Block.box(0, 10, 10, 16, 16, 16)
    );

    public PlanterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(AMOUNT, 0));
        this.potted = Blocks.AIR;
    }

    public PlanterBlock(Properties properties, Block  flower) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(AMOUNT, 1));
        this.potted = flower;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING).add(AMOUNT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clickedFace = context.getClickedFace();
        Direction facing = clickedFace.getAxis().isHorizontal() ? clickedFace : context.getHorizontalDirection().getOpposite();
        return this.defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (itemStack.isEmpty()) {
            if (this.isEmpty()) {
                return InteractionResult.PASS;
            }

            ItemStack plant = new ItemStack(this.potted);
            if (!player.addItem(plant)) {
                player.drop(plant, false);
            }

            int currentAmount = state.getValue(AMOUNT);

            if (currentAmount > 1) {
                level.setBlock(pos, state.setValue(AMOUNT, currentAmount - 1), Block.UPDATE_ALL);
            } else {
                level.setBlock(pos, ModBlocks.PLANTER.get().defaultBlockState()
                        .setValue(FACING, state.getValue(FACING)), Block.UPDATE_ALL);
            }
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

            return InteractionResult.SUCCESS;
        }

        if (!this.isEmpty()) {
            if (this.potted.asItem() == itemStack.getItem()) {
                int currentAmount = state.getValue(AMOUNT);
                if (currentAmount < 3) {
                    level.setBlock(pos, state.setValue(AMOUNT, currentAmount + 1), Block.UPDATE_ALL);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                    itemStack.consume(1, player);
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        }

        BlockState newContents = (itemStack.getItem() instanceof BlockItem blockItem ?
                getFullPot(blockItem) : Blocks.AIR).defaultBlockState();

        if (newContents.isAir()) {
            return InteractionResult.PASS;
        }

        level.setBlock(pos, newContents.setValue(FACING, state.getValue(FACING)).setValue(AMOUNT, 1), Block.UPDATE_ALL);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        itemStack.consume(1, player);

        return InteractionResult.SUCCESS;
    }

    private Block getFullPot(BlockItem blockItem) {
        Block plantBlock = blockItem.getBlock();

        DeferredBlock<Block> planter = ModBlocks.PLANTERS.get(plantBlock);
        if (planter != null) {
            return planter.get();
        }
        return Blocks.AIR;
    }

    private boolean isEmpty() {
        return this.potted == Blocks.AIR;
    }
}
