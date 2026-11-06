package com.amit.buildingadditions.datagen;

import com.amit.buildingadditions.BuildingAdditions;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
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

    public static final ModelTemplate SHUTTER = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/shutters")),
            Optional.empty(),
            TextureSlot.TEXTURE
    );

    public static final ModelTemplate SHUTTER_OPEN = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/shutters_open")),
            Optional.empty(),
            TextureSlot.TEXTURE
    );
    public static final ModelTemplate PLANTER_CROSS_1 = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/planter_cross_1")),
            Optional.empty(),
            TextureSlot.PLANT
    );

    public static final ModelTemplate PLANTER_CROSS_2 = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/planter_cross_2")),
            Optional.empty(),
            TextureSlot.PLANT
    );

    public static final ModelTemplate PLANTER_CROSS_3 = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/planter_cross_3")),
            Optional.empty(),
            TextureSlot.PLANT
    );

    public static final TextureSlot MIDDLE = TextureSlot.create("middle", TextureSlot.END);

    public static final ModelTemplate DOOR_BOTTOM_LEFT = ModelTemplates.create("door_bottom_left", "_bottom_left", TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_BOTTOM_LEFT_OPEN = ModelTemplates.create("door_bottom_left_open", "_bottom_left_open", TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_BOTTOM_RIGHT = ModelTemplates.create("door_bottom_right", "_bottom_right", TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_BOTTOM_RIGHT_OPEN = ModelTemplates.create("door_bottom_right_open", "_bottom_right_open", MIDDLE, TextureSlot.TOP, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_TOP_LEFT = ModelTemplates.create("door_top_left", "_top_left", TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_TOP_LEFT_OPEN = ModelTemplates.create("door_top_left_open", "_top_left_open", TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_TOP_RIGHT = ModelTemplates.create("door_top_right", "_top_right", TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_TOP_RIGHT_OPEN = ModelTemplates.create("door_top_right_open", "_top_right_open", TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);

    public static final ModelTemplate DOOR_MIDDLE_LEFT = new ModelTemplate(Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/door_middle_left")) , Optional.of("_middle_left"), TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_MIDDLE_LEFT_OPEN = new ModelTemplate(Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/door_middle_left_open")) , Optional.of("_middle_left_open"), TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_MIDDLE_RIGHT = new ModelTemplate(Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/door_middle_right")) , Optional.of("_middle_right"), TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);
    public static final ModelTemplate DOOR_MIDDLE_RIGHT_OPEN = new ModelTemplate(Optional.of(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "block/door_middle_right_open")) , Optional.of("_middle_right_open"), TextureSlot.TOP, MIDDLE, TextureSlot.BOTTOM);

}
