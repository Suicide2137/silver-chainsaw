package com.example.modobozu.client.model;

import com.example.modobozu.animals.HammerProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class HammerProjectileModel extends EntityModel<HammerProjectile> {

    private final ModelPart root;
    private final ModelPart hammer;

    public HammerProjectileModel(ModelPart root) {
        this.root = root;
        this.hammer = root.getChild("hammer");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        PartDefinition hammer = parts.addOrReplaceChild("hammer",
                CubeListBuilder.create().texOffs(40, 100)
                        .addBox(-2.1418F, -1.7948F, -27.3879F, 4.0F, 4.0F, 38.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-0.3367F, 11.4623F, -2.3778F, 0.0F, 0.0F, 0.0F));

        hammer.addOrReplaceChild("cube_r2",
                CubeListBuilder.create().texOffs(117, 105)
                        .addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-5.3918F, 5.2052F, -36.3879F, 0.0F, 0.0F, 1.5708F));

        hammer.addOrReplaceChild("cube_r3",
                CubeListBuilder.create().texOffs(117, 105)
                        .addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-5.3918F, -5.2948F, -36.3879F, 0.0F, 0.0F, 1.5708F));

        hammer.addOrReplaceChild("cube_r4",
                CubeListBuilder.create().texOffs(4, 117)
                        .addBox(-9.5F, -4.5F, -4.5F, 20.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.1082F, 0.7052F, -31.8879F, 0.0F, 0.0F, 1.5708F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(HammerProjectile entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // Spin around local X so the hammer tumbles end-over-end as it flies.
        // The renderer already points the model along the flight direction,
        // so this rotation is applied on top and makes the head trace a circle.
        this.hammer.xRot = ageInTicks * 0.7f;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer,
                               int light, int overlay, int color) {
        this.root.render(poseStack, consumer, light, overlay, color);
    }
}