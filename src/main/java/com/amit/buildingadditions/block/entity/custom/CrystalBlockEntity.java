package com.amit.buildingadditions.block.entity.custom;

import com.amit.buildingadditions.block.ModBlocks;
import com.amit.buildingadditions.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CrystalBlockEntity extends BlockEntity {

    public CrystalBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.CRYSTAL_BLOCK_ENTITY.get(), worldPosition, blockState);
    }
}
