package com.amit.buildingadditions.datagen;

import com.amit.buildingadditions.BuildingAdditions;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public class ModModelTemplates {
    public static final ModelTemplate TRIM = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/template_trim")),
            Optional.empty(),
            TextureSlot.TEXTURE
    );
    public static final ModelTemplate TRIM_CORNER = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/template_trim_corner")),
            Optional.empty(),
            TextureSlot.TEXTURE
    );
    public static final ModelTemplate TRIM_CORRIDOR = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/template_trim_corridor")),
            Optional.empty(),
            TextureSlot.TEXTURE
    );
    public static final ModelTemplate TRIM_DEADEND = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/template_trim_deadend")),
            Optional.empty(),
            TextureSlot.TEXTURE
    );
    public static final ModelTemplate TRIM_FULL = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/template_trim_full")),
            Optional.empty(),
            TextureSlot.TEXTURE
    );

}
