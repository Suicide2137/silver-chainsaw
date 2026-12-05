package com.example.modobozu.client;

import com.example.modobozu.ModAttachments;
import com.example.modobozu.ModObozu;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;

public class CowSkinLayer extends RenderLayer<Cow, CowModel<Cow>> {
    private static final ResourceLocation STAGE_1 = ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/entity/cow/cow_skinned_1.png");
    private static final ResourceLocation STAGE_2 = ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/entity/cow/cow_skinned_2.png");
    private static final ResourceLocation STAGE_3 = ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/entity/cow/cow_skinned_3.png");

    public CowSkinLayer(RenderLayerParent<Cow, CowModel<Cow>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Cow cow,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        int stage = cow.getData(ModAttachments.SKIN_STAGE);
        if (stage <= 0) return;

        ResourceLocation texture = switch (stage) {
            case 1 -> STAGE_1;
            case 2 -> STAGE_2;
            case 3 -> STAGE_3;
            default -> null;
        };

        if (texture != null) {
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(texture));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, LivingEntityRenderer.getOverlayCoords(cow, 0.0F));
        }
    }
}