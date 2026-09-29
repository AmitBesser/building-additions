package com.amit.buildingadditions.datagen;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.ModBlocks;
import com.amit.buildingadditions.block.custom.CandleHolder;
import com.amit.buildingadditions.block.custom.TrimBlock;
import com.amit.buildingadditions.block.custom.WallCandleHolder;
import com.mojang.math.Quadrant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.spongepowered.asm.mixin.injection.struct.InjectorGroupInfo;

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

        blockModels.createNonTemplateModelBlock(ModBlocks.CANDLE_HOLDER.get());
        Identifier modelLocation = ModelLocationUtils.getModelLocation(ModBlocks.WALL_CANDLE_HOLDER.get());
        MultiVariant wallCandleHolder = BlockModelGenerators.plainVariant(modelLocation);
        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ModBlocks.WALL_CANDLE_HOLDER.get()).with(
                        PropertyDispatch.initial(WallCandleHolder.FACING)
                                .select(Direction.NORTH, wallCandleHolder)
                                .select(Direction.EAST, wallCandleHolder.with(Y_ROT_90))
                                .select(Direction.SOUTH, wallCandleHolder.with(Y_ROT_180))
                                .select(Direction.WEST, wallCandleHolder.with(Y_ROT_270))
                )
        );

        blockModels.createNonTemplateModelBlock(ModBlocks.PYRAMID.get());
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
}
