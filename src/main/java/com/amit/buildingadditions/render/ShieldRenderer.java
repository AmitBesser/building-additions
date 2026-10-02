package com.amit.buildingadditions.render;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.entity.custom.ShieldBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public class ShieldRenderer implements BlockEntityRenderer<ShieldBlockEntity, ShieldRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "textures/entity/earth.png");

    public ShieldRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public ShieldRenderState createRenderState() {
        return new ShieldRenderState();
    }

    @Override
    public void extractRenderState(ShieldBlockEntity blockEntity, ShieldRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        long time = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0;
        state.animationTime = time + partialTicks;
    }

    @Override
    public AABB getRenderBoundingBox(ShieldBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(4.0D);
    }

    @Override
    public void submit(ShieldRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);

        poseStack.mulPose(Axis.YP.rotationDegrees(state.animationTime));
        submitUVSphere(submitNodeCollector, poseStack, RenderTypes.entitySolid(TEXTURE));

        poseStack.popPose();
    }


    private static void submitUVSphere(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, RenderType renderType) {
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
            float radius = 3f;
            int stacks = 16;
            int slices = 24;

            int color = 0xFFFFFFFF;
            int light = 15728880;
            int overlay = OverlayTexture.NO_OVERLAY;

            for (int i = 0; i < stacks; ++i) {
                float theta1 = (float) (i * Math.PI / stacks);
                float theta2 = (float) ((i + 1) * Math.PI / stacks);

                float v0 = (float) i / stacks;
                float v1 = (float) (i + 1) / stacks;

                for (int j = 0; j < slices; ++j) {
                    float phi1 = (float) (j * 2 * Math.PI / slices);
                    float phi2 = (float) ((j + 1) * 2 * Math.PI / slices);

                    float u0 = 1.0f - (float) j / slices;
                    float u1 = 1.0f - (float) (j + 1) / slices;

                    Vector3f p1 = getSpherePoint(radius, theta2, phi1); // Bottom-Left
                    Vector3f p2 = getSpherePoint(radius, theta2, phi2); // Bottom-Right
                    Vector3f p3 = getSpherePoint(radius, theta1, phi2); // Top-Right
                    Vector3f p4 = getSpherePoint(radius, theta1, phi1); // Top-Left

                    Vector3f n1 = new Vector3f(p1).normalize();
                    Vector3f n2 = new Vector3f(p2).normalize();
                    Vector3f n3 = new Vector3f(p3).normalize();
                    Vector3f n4 = new Vector3f(p4).normalize();


//                    // Inside
//                    // top left (p4)
//                    vertexConsumer.addVertex(pose, p4.x(), p4.y(), p4.z())
//                            .setColor(color).setUv(u0, v0).setOverlay(overlay).setLight(light)
//                            .setNormal(pose, n4.x(), n4.y(), n4.z());
//
//                    // bottom left (p1)
//                    vertexConsumer.addVertex(pose, p1.x(), p1.y(), p1.z())
//                            .setColor(color).setUv(u0, v1).setOverlay(overlay).setLight(light)
//                            .setNormal(pose, n1.x(), n1.y(), n1.z());
//
//                    // bottom right (p2)
//                    vertexConsumer.addVertex(pose, p2.x(), p2.y(), p2.z())
//                            .setColor(color).setUv(u1, v1).setOverlay(overlay).setLight(light)
//                            .setNormal(pose, n2.x(), n2.y(), n2.z());
//
//                    // top right (p3)
//                    vertexConsumer.addVertex(pose, p3.x(), p3.y(), p3.z())
//                            .setColor(color).setUv(u1, v0).setOverlay(overlay).setLight(light)
//                            .setNormal(pose, n3.x(), n3.y(), n3.z());


                    // Outside
                    // top left (p4)
                    vertexConsumer.addVertex(pose, p4.x(), p4.y(), p4.z())
                            .setColor(color).setUv(u0, v0).setOverlay(overlay).setLight(light)
                            .setNormal(pose, n4.x(), n4.y(), n4.z());

                    // top right (p3)
                    vertexConsumer.addVertex(pose, p3.x(), p3.y(), p3.z())
                            .setColor(color).setUv(u1, v0).setOverlay(overlay).setLight(light)
                            .setNormal(pose, n3.x(), n3.y(), n3.z());

                    // bottom right (p2)
                    vertexConsumer.addVertex(pose, p2.x(), p2.y(), p2.z())
                            .setColor(color).setUv(u1, v1).setOverlay(overlay).setLight(light)
                            .setNormal(pose, n2.x(), n2.y(), n2.z());

                    // bottom left (p1)
                    vertexConsumer.addVertex(pose, p1.x(), p1.y(), p1.z())
                            .setColor(color).setUv(u0, v1).setOverlay(overlay).setLight(light)
                            .setNormal(pose, n1.x(), n1.y(), n1.z());
                }

            }
        });
    }

    private static Vector3f getSpherePoint(float radius, float theta, float phi) {
        float x = (float) (radius * Math.sin(theta) * Math.cos(phi));
        float y = (float) (radius * Math.cos(theta));
        float z = (float) (radius * Math.sin(theta) * Math.sin(phi));
        return new Vector3f(x, y, z);
    }
}
