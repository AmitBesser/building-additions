package com.amit.buildingadditions.block;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.custom.*;
import com.amit.buildingadditions.datagen.ModLangProvider;
import com.amit.buildingadditions.item.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.data.internal.NeoForgeBlockTagsProvider;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.GameData;

import java.util.*;
import java.util.function.Function;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BuildingAdditions.MODID);

    public static final DeferredBlock<Block> CANDLE_HOLDER = BLOCKS.registerBlock("candle_holder", CandleHolderBlock::new);
    public static final DeferredBlock<Block> WALL_CANDLE_HOLDER = BLOCKS.registerBlock("wall_candle_holder", WallCandleHolder::new);
    public static final DeferredBlock<Block> PYRAMID = registerBlock("pyramid", Pyramid::new);
    public static final DeferredBlock<Block> CRYSTAL = registerBlock("crystal", CrystalBlock::new);
    public static final DeferredBlock<Block> SHIELD = registerBlock("shield", ShieldBlock::new);

    public static final DeferredBlock<Block> PLANTER = registerBlock("planter", PlanterBlock::new);

    public static final List<Block> PLANTER_PLANTS = List.of(
            Blocks.DANDELION,
            Blocks.POPPY,
            Blocks.BLUE_ORCHID,
            Blocks.ALLIUM,
            Blocks.AZURE_BLUET,
            Blocks.RED_TULIP,
            Blocks.ORANGE_TULIP,
            Blocks.WHITE_TULIP,
            Blocks.PINK_TULIP,
            Blocks.OXEYE_DAISY,
            Blocks.CORNFLOWER,
            Blocks.LILY_OF_THE_VALLEY,
            Blocks.WITHER_ROSE,
            Blocks.TORCHFLOWER,
            Blocks.CLOSED_EYEBLOSSOM,
            Blocks.OPEN_EYEBLOSSOM,

            Blocks.OAK_SAPLING,
            Blocks.SPRUCE_SAPLING,
            Blocks.BIRCH_SAPLING,
            Blocks.JUNGLE_SAPLING,
            Blocks.ACACIA_SAPLING,
            Blocks.DARK_OAK_SAPLING,
            Blocks.CHERRY_SAPLING,
            Blocks.PALE_OAK_SAPLING,
            Blocks.MANGROVE_PROPAGULE,
            Blocks.BAMBOO,

            Blocks.RED_MUSHROOM,
            Blocks.BROWN_MUSHROOM,
            Blocks.CRIMSON_FUNGUS,
            Blocks.WARPED_FUNGUS,

            Blocks.CRIMSON_ROOTS,
            Blocks.WARPED_ROOTS,
            Blocks.DEAD_BUSH,
            Blocks.CACTUS,

            Blocks.FERN,
            Blocks.AZALEA,
            Blocks.FLOWERING_AZALEA
    );


    public static final List<WoodType> WOOD_TYPES = List.of(
            WoodType.OAK,
            WoodType.SPRUCE,
            WoodType.BIRCH,
            WoodType.JUNGLE,
            WoodType.ACACIA,
            WoodType.DARK_OAK,
            WoodType.MANGROVE,
            WoodType.CHERRY,
            WoodType.PALE_OAK,
            WoodType.BAMBOO,
            WoodType.CRIMSON,
            WoodType.WARPED
    );

    public static final Map<WoodType, DeferredBlock<Block>> TRIMS = new HashMap<>();
    public static final Map<WoodType, DeferredBlock<Block>> TALL_DOORS = new HashMap<>();
    public static final Map<WoodType, DeferredBlock<Block>> SHUTTERS = new HashMap<>();
    public static final Map<Block, DeferredBlock<Block>> PLANTERS = new HashMap<>();


    private static void registerTallDoors() {
        WOOD_TYPES.forEach(woodType -> {
            String name =  woodType.name() + "_tall_door";
            DeferredBlock<Block> tallDoor = BLOCKS.registerBlock(name, properties -> new TallDoorBlock(woodType.setType(), properties
                    .mapColor(BuiltInRegistries.BLOCK.get(Identifier.withDefaultNamespace(woodType.name() + "_planks")).get().value().defaultMapColor())
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(3.0F)
                    .noOcclusion()
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)
                    .sound(SoundType.WOOD)
            ));
            TALL_DOORS.put(woodType, tallDoor);
        });
    }

    private static void registerShutters() {
        WOOD_TYPES.forEach(woodType -> {
            String name =  woodType.name() + "_shutters";
            DeferredBlock<Block> shutter = registerBlock(name, properties -> new ShuttersBlock(woodType.setType(), properties
                    .mapColor(BuiltInRegistries.BLOCK.get(Identifier.withDefaultNamespace(woodType.name() + "_planks")).get().value().defaultMapColor())
                    .forceSolidOn()
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.0F)
                    .ignitedByLava()
            ));
            SHUTTERS.put(woodType, shutter);
        });
    }

    private static void registerTrims() {
        WOOD_TYPES.forEach(woodType -> {
            String name =  woodType.name() + "_trim";
            DeferredBlock<Block> trim = registerBlock(name, properties -> new TrimBlock(properties.strength(2.0F, 3.0F).sound(SoundType.WOOD)));
            TRIMS.put(woodType, trim);
        });
    }

    private static void registerPlanters() {
        PLANTER_PLANTS.forEach(plant -> {
            String name = BuiltInRegistries.BLOCK.getKey(plant).getPath();
            DeferredBlock<Block> planter = registerBlock("planter_" + name, properties -> new PlanterBlock(properties, plant));
            PLANTERS.put(plant, planter);
        });
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> function) {
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.registerItem(name, properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        registerTrims();
        registerTallDoors();
        registerShutters();
        registerPlanters();
    }
}
