package com.amit.buildingadditions.item;

import com.amit.buildingadditions.BuildingAdditions;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BuildingAdditions.MODID);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
