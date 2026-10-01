package com.amit.buildingadditions.datagen;

import com.amit.buildingadditions.block.ModBlocks;
import com.amit.buildingadditions.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Arrays;
import java.util.Map;

public class ModLangProvider extends LanguageProvider {
    public ModLangProvider(PackOutput output, String modid, String locale) {
        super(output, modid, locale);
    }

    @Override
    protected void addTranslations() {
        for (Map.Entry<WoodType, DeferredBlock<Block>> entry : ModBlocks.TRIMS.entrySet()) {
            String name = Arrays.stream(entry.getKey().name().split("_")).map(str -> str.substring(0,1).toUpperCase() + str.substring(1)).reduce("", (s1, s2) -> s1 + " " + s2);
            add(entry.getValue().get(), name.substring(1) + " Trim");
        }
        for (Map.Entry<WoodType, DeferredBlock<Block>> entry : ModBlocks.TALL_DOORS.entrySet()) {
            String name = Arrays.stream(entry.getKey().name().split("_")).map(str -> str.substring(0,1).toUpperCase() + str.substring(1)).reduce("", (s1, s2) -> s1 + " " + s2);
            add(entry.getValue().get(), name.substring(1) + " Tall Door");
        }
        add(ModBlocks.PYRAMID.get(), "Pyramid");
        add(ModBlocks.CANDLE_HOLDER.get(), "Candle Holder");
        add(ModBlocks.WALL_CANDLE_HOLDER.get(), "Wall Candle Holder");

        add(ModItems.CANDLE_HOLDER.get(), "Candle Holder");

        add("buildingAdditions.itemGroup.blocks", "Building Additions Blocks");
    }
}
