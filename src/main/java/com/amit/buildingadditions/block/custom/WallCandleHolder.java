package com.amit.buildingadditions.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

public class WallCandleHolder extends HorizontalDirectionalBlock {
    public static final MapCodec<WallCandleHolder> CODEC = simpleCodec(WallCandleHolder::new);

    public static final Map<Direction, VoxelShape> SHAPE = Shapes.rotateHorizontal(Shapes.or(
            Block.box(5, 4, 15, 11, 12, 16),
            Block.box(6, 3, 15, 10, 13, 16),
            Block.box(6, 7, 6, 10, 8, 10),
            Block.box(6, 14, 6, 10, 15, 10),
            Block.box(6, 8, 14, 10, 12, 15),
            Block.box(5, 15, 5, 11, 16, 11),
            Block.box(6, 4, 7, 10, 6, 9),
            Block.box(7, 4, 6, 9, 6, 10),
            Block.box(7, 4, 7, 9, 14, 9),
            Block.box(7, 9, 12, 9, 11, 14),
            Block.box(7, 0, 7, 9, 4, 9)
    ));

    public WallCandleHolder(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clickedFace = context.getClickedFace();
        Direction facing = clickedFace.getAxis().isHorizontal() ? clickedFace : context.getHorizontalDirection().getOpposite();
        return this.defaultBlockState().setValue(FACING, facing);
    }
}
