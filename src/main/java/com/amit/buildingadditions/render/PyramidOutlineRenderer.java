package com.amit.buildingadditions.render;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.submit.RenderPhaseKeys;
import org.joml.Vector3f;

@EventBusSubscriber(modid = BuildingAdditions.MODID, value = Dist.CLIENT)
public class PyramidOutlineRenderer{
    private static final int DEFAULT_LINE_COLOR = ARGB.black(0x66);

    @SubscribeEvent
    public static void onBlockOutline(ExtractBlockOutlineRenderStateEvent event){
        BlockHitResult result = event.getHitResult();
        ClientLevel level = event.getLevel();

        BlockState state = level.getBlockState(result.getBlockPos());

        if (!state.is(ModBlocks.PYRAMID.get())) return;

        Vec3 offset = Vec3.atLowerCornerOf(result.getBlockPos()).subtract(event.getCamera().position());

        event.addCustomRenderer(((renderState, submitNodeCollector, poseStack, levelRenderState) -> {
            poseStack.pushPose();
            poseStack.translate(offset.x, offset.y, offset.z);

            float lineWidth = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
            boolean isTranslucent = renderState.isTranslucent();

            submitPyramid(submitNodeCollector, poseStack, RenderTypes.lines(), DEFAULT_LINE_COLOR, lineWidth, isTranslucent);
            poseStack.popPose();
            return true;
        }));
    }

    private static void submitPyramid(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, RenderType lines, int color, float lineWidth, boolean isTranslucent) {
        var phase = isTranslucent ? RenderPhaseKeys.AFTER_TERRAIN : RenderPhaseKeys.SHAPE_OUTLINES;

        SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer = (pose, buffer) -> {
            Vector3f normal = new Vector3f();

            drawLine(pose, buffer, color, lineWidth, normal, 0, 0, 0, 1, 0, 0);
            drawLine(pose, buffer, color, lineWidth, normal, 1, 0, 0, 1, 0, 1);
            drawLine(pose, buffer, color, lineWidth, normal, 1, 0, 1, 0, 0, 1);
            drawLine(pose, buffer, color, lineWidth, normal, 0, 0, 1, 0, 0, 0);

            drawLine(pose, buffer, color, lineWidth, normal, 0, 0, 0, 0.5f, 1, 0.5f);
            drawLine(pose, buffer, color, lineWidth, normal, 1, 0, 0, 0.5f, 1, 0.5f);
            drawLine(pose, buffer, color, lineWidth, normal, 1, 0, 1, 0.5f, 1, 0.5f);
            drawLine(pose, buffer, color, lineWidth, normal, 0, 0, 1, 0.5f, 1, 0.5f);
        };

        submitNodeCollector.submitSpecial(phase, new CustomFeatureRenderer.Submit(poseStack.last().copy(), lines, customGeometryRenderer));
    }

    private static void drawLine(PoseStack.Pose pose, VertexConsumer buffer, int color, float lineWidth, Vector3f normal,
                                 float x1, float y1, float z1, float x2, float y2, float z2) {
        normal.set(x2 - x1, y2 - y1, z2 - z1).normalize();

        buffer.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose,  normal).setLineWidth(lineWidth);
        buffer.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose,  normal).setLineWidth(lineWidth);
    }
}

