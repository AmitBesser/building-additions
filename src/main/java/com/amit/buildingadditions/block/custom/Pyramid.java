package com.amit.buildingadditions.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.SliceShape;
import net.minecraft.world.phys.shapes.VoxelShape;

public class Pyramid extends Block {
    public static final VoxelShape SHAPE = makePyramidShape();

    public Pyramid(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private static VoxelShape makePyramidShape() {
        VoxelShape shape = Shapes.empty();

        for (int i = 0; i < 16; i++) {
            double min = i * 0.5;
            double max = 16.0 - (i * 0.5);

            double yMin = i;
            double yMax = i + 1;

            VoxelShape layer = Block.box(min, yMin, min, max, yMax, max);
            shape = Shapes.or(shape, layer);
        }
        return shape.optimize();
    }
}
