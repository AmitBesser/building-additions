package com.amit.buildingadditions.datagen;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.ModBlocks;
import com.amit.buildingadditions.block.custom.*;
import com.amit.buildingadditions.item.ModItems;
import com.mojang.math.Quadrant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.*;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Map;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, BuildingAdditions.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        for (Map.Entry<WoodType, DeferredBlock<Block>> entry : ModBlocks.TRIMS.entrySet()) {
            generateTrim(blockModels, entry.getValue().get(), Identifier.withDefaultNamespace("block/" + entry.getKey().name() + "_planks"));
        }

        for (Map.Entry<WoodType, DeferredBlock<Block>> entry : ModBlocks.TALL_DOORS.entrySet()) {
            generateDoor(blockModels, entry.getValue().get());
            itemModels.generateFlatItem(ModItems.TALL_DOORS.get(entry.getKey()).get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        }

        for (Map.Entry<WoodType, DeferredBlock<Block>> entry : ModBlocks.SHUTTERS.entrySet()) {
            generateShutter(blockModels, entry.getValue().get(), Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/" + entry.getKey().name() + "_shutters"));
        }

        for (Map.Entry<Block, DeferredBlock<Block>> entry : ModBlocks.PLANTERS.entrySet()) {
            generatePlanter(blockModels, entry.getKey(), entry.getValue().get());
        }

        blockModels.createNonTemplateModelBlock(ModBlocks.CANDLE_HOLDER.get());

        Identifier wallCandleModelLocation = ModelLocationUtils.getModelLocation(ModBlocks.WALL_CANDLE_HOLDER.get());
        MultiVariant wallCandleHolder = BlockModelGenerators.plainVariant(wallCandleModelLocation);
        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ModBlocks.WALL_CANDLE_HOLDER.get()).with(
                        PropertyDispatch.initial(WallCandleHolder.FACING)
                                .select(Direction.NORTH, wallCandleHolder)
                                .select(Direction.EAST, wallCandleHolder.with(Y_ROT_90))
                                .select(Direction.SOUTH, wallCandleHolder.with(Y_ROT_180))
                                .select(Direction.WEST, wallCandleHolder.with(Y_ROT_270))
                )
        );

        Identifier planterModelLocation = ModelLocationUtils.getModelLocation(ModBlocks.PLANTER.get());
        MultiVariant planterModel = BlockModelGenerators.plainVariant(planterModelLocation);
        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ModBlocks.PLANTER.get()).with(
                        PropertyDispatch.initial(PlanterBlock.FACING)
                                .select(Direction.NORTH, planterModel)
                                .select(Direction.EAST, planterModel.with(Y_ROT_90))
                                .select(Direction.SOUTH, planterModel.with(Y_ROT_180))
                                .select(Direction.WEST, planterModel.with(Y_ROT_270))
                )
        );

        BuildingAdditions.LOGGER.info("Planter as Item" + ModBlocks.PLANTER.get().asItem());
        itemModels.generateFlatItem(ModBlocks.PLANTER.get().asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);



        blockModels.createNonTemplateModelBlock(ModBlocks.PYRAMID.get());
        blockModels.createNonTemplateModelBlock(ModBlocks.CRYSTAL.get());
        blockModels.createNonTemplateModelBlock(ModBlocks.SHIELD.get());


    }

    private static void generateShutter(BlockModelGenerators blockModelGenerators, Block block, Identifier textureId) {
        TextureMapping mapping = new TextureMapping().put(TextureSlot.TEXTURE, new Material(textureId));

        Identifier shuttersModelId = ModModelTemplates.SHUTTER.createWithSuffix(
                block, "", mapping, blockModelGenerators.modelOutput
        );
        Identifier shuttersOpenModelId = ModModelTemplates.SHUTTER_OPEN.createWithSuffix(
                block, "_open", mapping, blockModelGenerators.modelOutput
        );
        MultiVariant shuttersClosed =  BlockModelGenerators.plainVariant(shuttersModelId);
        MultiVariant shuttersOpen =  BlockModelGenerators.plainVariant(shuttersOpenModelId);
        blockModelGenerators.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block).with(
                        PropertyDispatch.initial(BlockStateProperties.OPEN)
                                .select(false, shuttersClosed)
                                .select(true, shuttersOpen)
                ).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING_ALT)
        );
    }


    private static final VariantMutator UV_LOCK = VariantMutator.UV_LOCK.withValue(true);
    private static final VariantMutator Y_ROT_90 = VariantMutator.Y_ROT.withValue(Quadrant.R90);
    private static final VariantMutator Y_ROT_180 = VariantMutator.Y_ROT.withValue(Quadrant.R180);
    private static final VariantMutator Y_ROT_270 = VariantMutator.Y_ROT.withValue(Quadrant.R270);

    private void generateTrim(BlockModelGenerators blockModelGenerators, Block block, Identifier textureId) {
        TextureMapping mapping = new TextureMapping().put(TextureSlot.TEXTURE, new Material(textureId));

        Identifier trimModelId = ModModelTemplates.TRIM.createWithSuffix(
                block, "", mapping, blockModelGenerators.modelOutput
        );
        Identifier cornerModelId = ModModelTemplates.TRIM_CORNER.createWithSuffix(
                block, "_corner", mapping, blockModelGenerators.modelOutput
        );
        Identifier corridorModelId = ModModelTemplates.TRIM_CORRIDOR.createWithSuffix(
                block, "_corridor", mapping, blockModelGenerators.modelOutput
        );
        Identifier deadendModelId = ModModelTemplates.TRIM_DEADEND.createWithSuffix(
                block, "_deadend", mapping, blockModelGenerators.modelOutput
        );
        Identifier fullModelId = ModModelTemplates.TRIM_FULL.createWithSuffix(
                block, "_full", mapping, blockModelGenerators.modelOutput
        );

        MultiVariant trim = BlockModelGenerators.plainVariant(trimModelId);
        MultiVariant corner = BlockModelGenerators.plainVariant(cornerModelId);
        MultiVariant corridor = BlockModelGenerators.plainVariant(corridorModelId);
        MultiVariant deadend = BlockModelGenerators.plainVariant(deadendModelId);
        MultiVariant full = BlockModelGenerators.plainVariant(fullModelId);

        blockModelGenerators.blockStateOutput.accept(
                createTrim(block, trim, corner, corridor, deadend, full)
        );
    }

    private static BlockModelDefinitionGenerator createTrim(
            Block block,
            MultiVariant trim,
            MultiVariant corner,
            MultiVariant corridor,
            MultiVariant deadend,
            MultiVariant full
    ) {
        return MultiVariantGenerator.dispatch(block)
                .with(
                        PropertyDispatch.initial(TrimBlock.NORTH, TrimBlock.EAST, TrimBlock.SOUTH, TrimBlock.WEST)
                                .select(false, false, false, false, trim)
                                .select(true,  false, false, false, trim)
                                .select(false, true,  false, false, trim.with(Y_ROT_90))
                                .select(false, false, true,  false, trim.with(Y_ROT_180))
                                .select(false, false, false, true,  trim.with(Y_ROT_270))

                                .select(true,  true,  false, false, corner)
                                .select(false, true,  true,  false, corner.with(Y_ROT_90))
                                .select(false, false, true,  true,  corner.with(Y_ROT_180))
                                .select(true,  false, false, true,  corner.with(Y_ROT_270))

                                .select(true,  false, true,  false, corridor)
                                .select(false, true,  false, true,  corridor.with(Y_ROT_90))

                                .select(true,  true,  false, true,  deadend)
                                .select(true,  true,  true,  false, deadend.with(Y_ROT_90))
                                .select(false, true,  true,  true,  deadend.with(Y_ROT_180))
                                .select(true,  false, true,  true,  deadend.with(Y_ROT_270))

                                .select(true,  true,  true,  true,  full)
                );
    }

    public void generateDoor(BlockModelGenerators blockModelGenerators, Block door) {
        TextureMapping mapping = tallDoor(door);
        MultiVariant doorBottomLeft = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_BOTTOM_LEFT.create(door, mapping, blockModelGenerators.modelOutput));
        MultiVariant doorBottomLeftOpen = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_BOTTOM_LEFT_OPEN.create(door, mapping, blockModelGenerators.modelOutput));
        MultiVariant doorBottomRight = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_BOTTOM_RIGHT.create(door, mapping, blockModelGenerators.modelOutput));
        MultiVariant doorBottomRightOpen = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_BOTTOM_RIGHT_OPEN.create(door, mapping, blockModelGenerators.modelOutput));

        MultiVariant doorMiddleLeft = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_MIDDLE_LEFT.create(door, mapping, blockModelGenerators.modelOutput));
        MultiVariant doorMiddleLeftOpen = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_MIDDLE_LEFT_OPEN.create(door, mapping, blockModelGenerators.modelOutput));
        MultiVariant doorMiddleRight = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_MIDDLE_RIGHT.create(door, mapping, blockModelGenerators.modelOutput));
        MultiVariant doorMiddleRightOpen = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_MIDDLE_RIGHT_OPEN.create(door, mapping, blockModelGenerators.modelOutput));

        MultiVariant doorTopLeft = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_TOP_LEFT.create(door, mapping, blockModelGenerators.modelOutput));
        MultiVariant doorTopLeftOpen = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_TOP_LEFT_OPEN.create(door, mapping, blockModelGenerators.modelOutput));
        MultiVariant doorTopRight = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_TOP_RIGHT.create(door, mapping, blockModelGenerators.modelOutput));
        MultiVariant doorTopRightOpen = BlockModelGenerators.plainVariant(ModModelTemplates.DOOR_TOP_RIGHT_OPEN.create(door, mapping, blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput
                .accept(
                        generateDoor(
                                door,
                                doorBottomLeft,
                                doorBottomLeftOpen,
                                doorBottomRight,
                                doorBottomRightOpen,
                                doorMiddleLeft,
                                doorMiddleLeftOpen,
                                doorMiddleRight,
                                doorMiddleRightOpen,
                                doorTopLeft,
                                doorTopLeftOpen,
                                doorTopRight,
                                doorTopRightOpen
                        )
                );
    }

    public static TextureMapping tallDoor(Block block) {
        return new TextureMapping().put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top")).put(ModModelTemplates.MIDDLE, TextureMapping.getBlockTexture(block, "_middle")).put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(block, "_bottom"));
    }

    private static BlockModelDefinitionGenerator generateDoor(
            Block block,
            MultiVariant bottomLeft,
            MultiVariant bottomLeftOpen,
            MultiVariant bottomRight,
            MultiVariant bottomRightOpen,
            MultiVariant middleLeft,
            MultiVariant middleLeftOpen,
            MultiVariant middleRight,
            MultiVariant middleRightOpen,
            MultiVariant topLeft,
            MultiVariant topLeftOpen,
            MultiVariant topRight,
            MultiVariant topRightOpen
    ) {
        return MultiVariantGenerator.dispatch(block)
                .with(
                        PropertyDispatch.initial(
                                        BlockStateProperties.HORIZONTAL_FACING,
                                        TallDoorBlock.TRIPE_BLOCK_HALF,
                                        BlockStateProperties.DOOR_HINGE,
                                        BlockStateProperties.OPEN
                                )
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.LEFT, false, bottomLeft)
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.LEFT, false, bottomLeft.with(Y_ROT_90))
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.LEFT, false, bottomLeft.with(Y_ROT_180))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.LEFT, false, bottomLeft.with(Y_ROT_270))
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.RIGHT, false, bottomRight)
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.RIGHT, false, bottomRight.with(Y_ROT_90))
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.RIGHT, false, bottomRight.with(Y_ROT_180))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.RIGHT, false, bottomRight.with(Y_ROT_270))
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.LEFT, true, bottomLeftOpen.with(Y_ROT_90))
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.LEFT, true, bottomLeftOpen.with(Y_ROT_180))
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.LEFT, true, bottomLeftOpen.with(Y_ROT_270))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.LEFT, true, bottomLeftOpen)
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.RIGHT, true, bottomRightOpen.with(Y_ROT_270))
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.RIGHT, true, bottomRightOpen)
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.RIGHT, true, bottomRightOpen.with(Y_ROT_90))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.LOWER, DoorHingeSide.RIGHT, true, bottomRightOpen.with(Y_ROT_180))

                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.LEFT, false, middleLeft)
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.LEFT, false, middleLeft.with(Y_ROT_90))
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.LEFT, false, middleLeft.with(Y_ROT_180))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.LEFT, false, middleLeft.with(Y_ROT_270))
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.RIGHT, false, middleRight)
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.RIGHT, false, middleRight.with(Y_ROT_90))
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.RIGHT, false, middleRight.with(Y_ROT_180))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.RIGHT, false, middleRight.with(Y_ROT_270))
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.LEFT, true, middleLeftOpen.with(Y_ROT_90))
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.LEFT, true, middleLeftOpen.with(Y_ROT_180))
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.LEFT, true, middleLeftOpen.with(Y_ROT_270))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.LEFT, true, middleLeftOpen)
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.RIGHT, true, middleRightOpen.with(Y_ROT_270))
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.RIGHT, true, middleRightOpen)
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.RIGHT, true, middleRightOpen.with(Y_ROT_90))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.MIDDLE, DoorHingeSide.RIGHT, true, middleRightOpen.with(Y_ROT_180))

                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.LEFT, false, topLeft)
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.LEFT, false, topLeft.with(Y_ROT_90))
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.LEFT, false, topLeft.with(Y_ROT_180))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.LEFT, false, topLeft.with(Y_ROT_270))
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.RIGHT, false, topRight)
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.RIGHT, false, topRight.with(Y_ROT_90))
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.RIGHT, false, topRight.with(Y_ROT_180))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.RIGHT, false, topRight.with(Y_ROT_270))
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.LEFT, true, topLeftOpen.with(Y_ROT_90))
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.LEFT, true, topLeftOpen.with(Y_ROT_180))
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.LEFT, true, topLeftOpen.with(Y_ROT_270))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.LEFT, true, topLeftOpen)
                                .select(Direction.EAST, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.RIGHT, true, topRightOpen.with(Y_ROT_270))
                                .select(Direction.SOUTH, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.RIGHT, true, topRightOpen)
                                .select(Direction.WEST, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.RIGHT, true, topRightOpen.with(Y_ROT_90))
                                .select(Direction.NORTH, TallDoorBlock.TripleBlockPart.UPPER, DoorHingeSide.RIGHT, true, topRightOpen.with(Y_ROT_180))
                );
    }

    public void generatePlanter(BlockModelGenerators blockModelGenerators, Block plant, Block planter) {
        TextureMapping planterTexture = new TextureMapping().put(TextureSlot.PLANT, TextureMapping.getBlockTexture(plant));

        Identifier planterModelLocation = ModelLocationUtils.getModelLocation(ModBlocks.PLANTER.get());
        MultiVariant planterModel = BlockModelGenerators.plainVariant(planterModelLocation);

        MultiVariant planterModelCross1 = BlockModelGenerators.plainVariant(
                ModModelTemplates.PLANTER_CROSS_1.createWithSuffix(planter, "_1", planterTexture, blockModelGenerators.modelOutput)
        );
        MultiVariant planterModelCross2 = BlockModelGenerators.plainVariant(
                ModModelTemplates.PLANTER_CROSS_2.createWithSuffix(planter, "_2", planterTexture, blockModelGenerators.modelOutput)
        );
        MultiVariant planterModelCross3 = BlockModelGenerators.plainVariant(
                ModModelTemplates.PLANTER_CROSS_3.createWithSuffix(planter, "_3", planterTexture, blockModelGenerators.modelOutput)
        );

        blockModelGenerators.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(planter).with(
                        PropertyDispatch.initial(PlanterBlock.FACING, PlanterBlock.AMOUNT)
                                .select(Direction.NORTH, 0, planterModel)
                                .select(Direction.EAST, 0, planterModel.with(Y_ROT_90))
                                .select(Direction.SOUTH, 0, planterModel.with(Y_ROT_180))
                                .select(Direction.WEST, 0, planterModel.with(Y_ROT_270))
                                .select(Direction.NORTH, 1, planterModelCross1)
                                .select(Direction.EAST, 1, planterModelCross1.with(Y_ROT_90))
                                .select(Direction.SOUTH, 1, planterModelCross1.with(Y_ROT_180))
                                .select(Direction.WEST, 1, planterModelCross1.with(Y_ROT_270))
                                .select(Direction.NORTH, 2, planterModelCross2)
                                .select(Direction.EAST, 2, planterModelCross2.with(Y_ROT_90))
                                .select(Direction.SOUTH, 2, planterModelCross2.with(Y_ROT_180))
                                .select(Direction.WEST, 2, planterModelCross2.with(Y_ROT_270))
                                .select(Direction.NORTH, 3, planterModelCross3)
                                .select(Direction.EAST, 3, planterModelCross3.with(Y_ROT_90))
                                .select(Direction.SOUTH, 3, planterModelCross3.with(Y_ROT_180))
                                .select(Direction.WEST, 3, planterModelCross3.with(Y_ROT_270))
                )
        );
    }
}
