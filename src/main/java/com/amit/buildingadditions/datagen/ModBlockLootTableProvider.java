package com.amit.buildingadditions.datagen;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.ModBlocks;
import com.amit.buildingadditions.block.custom.TallDoorBlock;
import com.amit.buildingadditions.block.custom.TrimBlock;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Map;
import java.util.Set;

public class ModBlockLootTableProvider extends BlockLootSubProvider {
    public ModBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        for (DeferredBlock<Block> trim : ModBlocks.TRIMS.values()) {
            dropSelf(trim.get());
        }
        for (DeferredBlock<Block> tallDoor : ModBlocks.TALL_DOORS.values()) {
            add(tallDoor.get(), this::createTallDoorTable);
        }
        for (DeferredBlock<Block> shutter : ModBlocks.SHUTTERS.values()) {
            dropSelf(shutter.get());
        }

        dropSelf(ModBlocks.CANDLE_HOLDER.get());
        dropSelf(ModBlocks.WALL_CANDLE_HOLDER.get());
        dropSelf(ModBlocks.PYRAMID.get());
        dropSelf(ModBlocks.CRYSTAL.get());
        dropSelf(ModBlocks.SHIELD.get());
        dropSelf(ModBlocks.PLANTER.get());

        for (Map.Entry<Block, DeferredBlock<Block>> entry : ModBlocks.PLANTERS.entrySet()) {
            dropSelf(entry.getValue().get());
        }

    }

    protected LootTable.Builder createTallDoorTable(Block block) {
        return this.createSinglePropConditionTable(block, TallDoorBlock.PART, TallDoorBlock.TripleBlockPart.LOWER);
    }

    protected LootTable.Builder createTrimDrops(Block block) {
        return LootTable.lootTable().withPool(
                LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(
                                LootItem.lootTableItem(block)
                                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(0)))
                                        .apply(
                                                SetItemCountFunction.setCount(ConstantValue.exactly(1.0F), true)
                                                        .when(hasFace(block, TrimBlock.NORTH))
                                        )
                                        .apply(
                                                SetItemCountFunction.setCount(ConstantValue.exactly(1.0F), true)
                                                        .when(hasFace(block, TrimBlock.EAST))
                                        )
                                        .apply(
                                                SetItemCountFunction.setCount(ConstantValue.exactly(1.0F), true)
                                                        .when(hasFace(block, TrimBlock.SOUTH))
                                        )
                                        .apply(
                                                SetItemCountFunction.setCount(ConstantValue.exactly(1.0F), true)
                                                        .when(hasFace(block, TrimBlock.WEST))
                                        )
                        )
        );
    }

    private LootItemBlockStatePropertyCondition.Builder hasFace(Block block, BooleanProperty property) {
        return LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(property, true));
    }
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
