package com.amit.buildingadditions;

import com.amit.buildingadditions.datagen.ModBlockLootTableProvider;
import com.amit.buildingadditions.datagen.ModBlockTagsProvider;
import com.amit.buildingadditions.datagen.ModLangProvider;
import com.amit.buildingadditions.datagen.ModModelProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Collections;
import java.util.List;

@EventBusSubscriber(modid = BuildingAdditions.MODID)
public class BuildingAdditionsDataGen {

    @SubscribeEvent
    public static void GatherClientData(GatherDataEvent.Client event) {
        DataGenerator dataGenerator = event.getGenerator();
        PackOutput packOutput = dataGenerator.getPackOutput();

        var lookupProvider = event.getLookupProvider();

        dataGenerator.addProvider(true, new ModModelProvider(packOutput));
        dataGenerator.addProvider(true, new LootTableProvider(packOutput, Collections.emptySet(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK)), lookupProvider));

        dataGenerator.addProvider(true, new ModLangProvider(packOutput, BuildingAdditions.MODID, "en_us"));
        dataGenerator.addProvider(true, new ModBlockTagsProvider(packOutput, lookupProvider));
    }
}
