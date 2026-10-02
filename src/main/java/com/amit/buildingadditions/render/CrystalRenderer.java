package com.amit.buildingadditions.render;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.entity.custom.CrystalBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class CrystalRenderer implements BlockEntityRenderer<CrystalBlockEntity, CrystalBlockEntityRenderState> {
    public static final ModelLayerLocation CRYSTAL_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(BuildingAdditions.MODID, "crystal"), "main");

    private final ModelPart coreModel;
    private final ModelPart shellModel;

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BuildingAdditions.MODID,"textures/entity/crystal.png");

    public CrystalRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(CRYSTAL_LAYER);

        coreModel = root.getChild("core");
        shellModel = root.getChild("shell");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partDefinition = meshdefinition.getRoot();

        partDefinition.addOrReplaceChild("core",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO
        );

        partDefinition.addOrReplaceChild("shell",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.ZERO
        );
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public CrystalBlockEntityRenderState createRenderState() {
        return new CrystalBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(CrystalBlockEntity blockEntity, CrystalBlockEntityRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        float animationTime = blockEntity.getLevel().getGameTime() + partialTicks;
        state.bobbing = Mth.sin(animationTime * 0.1f) * 0.1f;

        state.coreRotation = (animationTime * 3.0F) % 360;
        state.shellRotation = -(animationTime * 2.0F) % 360;

        state.coreScale = 1.0F + (Mth.sin(animationTime * 0.15f) * 0.1f);
    }

    @Override
    public void submit(CrystalBlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();

        poseStack.translate(0.5, 0.5 + state.bobbing, 0.5);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(state.coreRotation));
        poseStack.scale(state.coreScale, state.coreScale, state.coreScale);

        int packedLight = 15728880;

        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(TEXTURE), (snapshottedPose, vertexConsumer) -> {
            PoseStack tempPoseStack = new PoseStack();
            tempPoseStack.last().pose().set(snapshottedPose.pose());
            tempPoseStack.last().normal().set(snapshottedPose.normal());
            this.coreModel.render(tempPoseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        });

        poseStack.popPose();


        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(state.shellRotation));
        poseStack.mulPose(Axis.ZP.rotationDegrees(state.shellRotation * 0.5f));

        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TEXTURE), (snapshottedPose, vertexConsumer) -> {
            PoseStack temp = new PoseStack();
            temp.last().pose().set(snapshottedPose.pose());
            temp.last().normal().set(snapshottedPose.normal());

            this.shellModel.render(temp, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0x66FFFFFF);
        });
        poseStack.popPose();

        poseStack.popPose();
    }
}
