package com.amit.buildingadditions.render;

import com.amit.buildingadditions.BuildingAdditions;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class CustomRenderTypes extends RenderTypes {
    private static final Identifier STARS_TEXTURE = Identifier.fromNamespaceAndPath(BuildingAdditions.MODID,"textures/entity/stars.png");

    public static final RenderType MAGIC_MIRROR = RenderType.create(
            "magic_mirror",
            RenderSetup.builder(RenderPipelines.END_PORTAL)
                    .withTexture("Sampler0", STARS_TEXTURE)
                    .withTexture("Sampler1", STARS_TEXTURE)
                    .createRenderSetup()
    );
}
