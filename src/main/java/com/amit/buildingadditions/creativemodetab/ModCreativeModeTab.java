package com.amit.buildingadditions.creativemodetab;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =DeferredRegister.create(Registries.CREATIVE_MODE_TAB,  BuildingAdditions.MODID);

    public static final ResourceKey<CreativeModeTab> BUILDING_ADDITIONS = createKey("building_additions");

    public static final Supplier<CreativeModeTab> BUILDING_ADDITIONS_TAB = CREATIVE_MODE_TABS.register(BUILDING_ADDITIONS.identifier().getPath(),
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.TRIMS.get(WoodType.OAK)))
                    .title(Component.translatable("buildingAdditions.itemGroup.blocks"))
                    .displayItems((itemDisplayParameters, output) -> {
                        for(WoodType woodType : ModBlocks.WOOD_TYPES) {
                            output.accept(ModBlocks.TRIMS.get(woodType));
                            output.accept(ModBlocks.TALL_DOORS.get(woodType));
                            output.accept(ModBlocks.SHUTTERS.get(woodType));
                        }
                        output.accept(ModBlocks.CANDLE_HOLDER);
                        output.accept(ModBlocks.PYRAMID);
                        output.accept(ModBlocks.CRYSTAL);
                        output.accept(ModBlocks.SHIELD);
                    })
                    .build()
            );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }

    private static ResourceKey<CreativeModeTab> createKey(String id) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, id));
    }

}
