package com.amit.buildingadditions;

import com.amit.buildingadditions.block.ModBlocks;
import com.amit.buildingadditions.block.entity.ModBlockEntities;
import com.amit.buildingadditions.creativemodetab.ModCreativeModeTab;
import com.amit.buildingadditions.item.ModItems;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(BuildingAdditions.MODID)
public class BuildingAdditions {
    public static final String MODID = "buildingadditions";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BuildingAdditions(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModCreativeModeTab.register(modEventBus);
    }
}
