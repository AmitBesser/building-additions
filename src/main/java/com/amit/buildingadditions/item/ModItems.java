package com.amit.buildingadditions.item;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.ModBlocks;
import com.amit.buildingadditions.block.custom.TallDoorBlock;
import com.amit.buildingadditions.item.custom.CandleHolderItem;
import com.amit.buildingadditions.item.custom.TripleHighBlockItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BuildingAdditions.MODID);

    public static final DeferredItem<Item> CANDLE_HOLDER = ITEMS.registerItem("candle_holder",
            properties -> new CandleHolderItem(ModBlocks.CANDLE_HOLDER.get(), ModBlocks.WALL_CANDLE_HOLDER.get(), properties));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        registerTallDoors();
    }

    public static final Map<WoodType, DeferredItem<Item>> TALL_DOORS = new HashMap<>();

    public static void registerTallDoors() {
        ModBlocks.WOOD_TYPES.forEach(woodType -> {
            String name =  woodType.name() + "_tall_door";
            DeferredItem<Item> tallDoor = ITEMS.registerItem(name, properties -> new TripleHighBlockItem(ModBlocks.TALL_DOORS.get(woodType).get(), properties));
            TALL_DOORS.put(woodType, tallDoor);
        });
    }
}
