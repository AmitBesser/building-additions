package com.amit.buildingadditions.item.custom;

import net.minecraft.core.Direction;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;

public class CandleHolderItem extends StandingAndWallBlockItem {
    public CandleHolderItem(Block block, Block wallBlock, Properties properties) {
        super(block, wallBlock, Direction.DOWN, properties);
    }
}
