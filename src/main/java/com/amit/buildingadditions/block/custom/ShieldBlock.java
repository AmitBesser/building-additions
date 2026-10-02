package com.amit.buildingadditions.block.custom;

import com.amit.buildingadditions.block.entity.custom.ShieldBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class ShieldBlock extends BaseEntityBlock {
    private static final MapCodec<ShieldBlock> CODEC = simpleCodec(ShieldBlock::new);

    public ShieldBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new ShieldBlockEntity(worldPosition, blockState);
    }
}
