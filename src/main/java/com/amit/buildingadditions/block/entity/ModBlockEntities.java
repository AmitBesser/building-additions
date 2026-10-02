package com.amit.buildingadditions.block.entity;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.ModBlocks;
import com.amit.buildingadditions.block.entity.custom.CrystalBlockEntity;
import com.amit.buildingadditions.block.entity.custom.ShieldBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, BuildingAdditions.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrystalBlockEntity>> CRYSTAL_BLOCK_ENTITY = BLOCK_ENTITIES.register("crystal",
            () -> new BlockEntityType<>(CrystalBlockEntity::new, ModBlocks.CRYSTAL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShieldBlockEntity>> SHIELD_BLOCK_ENTITY = BLOCK_ENTITIES.register("shield",
            () -> new BlockEntityType<>(ShieldBlockEntity::new, ModBlocks.SHIELD.get()));


    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
