package com.amit.buildingadditions.item;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.ModBlocks;
import com.amit.buildingadditions.block.custom.CandleHolder;
import com.amit.buildingadditions.item.custom.CandleHolderItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BuildingAdditions.MODID);

    public static final DeferredItem<Item> CANDLE_HOLDER = ITEMS.registerItem("candle_holder",
            properties -> new CandleHolderItem(ModBlocks.CANDLE_HOLDER.get(), ModBlocks.WALL_CANDLE_HOLDER.get(), properties));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
