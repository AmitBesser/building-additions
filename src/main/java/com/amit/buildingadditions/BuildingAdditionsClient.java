package com.amit.buildingadditions;

import com.amit.buildingadditions.block.entity.ModBlockEntities;
import com.amit.buildingadditions.render.CrystalRenderer;
import com.amit.buildingadditions.render.ShieldRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = BuildingAdditions.MODID, value = Dist.CLIENT)
public class BuildingAdditionsClient {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CRYSTAL_BLOCK_ENTITY.get(), CrystalRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SHIELD_BLOCK_ENTITY.get(), ShieldRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CrystalRenderer.CRYSTAL_LAYER, CrystalRenderer::createBodyLayer);
    }
}
