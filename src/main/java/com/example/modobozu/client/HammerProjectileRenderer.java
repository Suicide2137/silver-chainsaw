package com.example.modobozu.client;

import com.example.modobozu.ModObozu;
import com.example.modobozu.animals.HammerProjectile;
import com.example.modobozu.client.model.HammerProjectileModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class HammerProjectileRenderer extends EntityRenderer<HammerProjectile> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/entity/boss_cow.png");

    private final HammerProjectileModel model;

    public HammerProjectileRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new HammerProjectileModel(ctx.bakeLayer(ModModelLayers.HAMMER_PROJECTILE));
    }

    @Override
    public ResourceLocation getTextureLocation(HammerProjectile entity) {
        return TEXTURE;
    }

    @Override
    public void render(HammerProjectile entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int light) {

        poseStack.pushPose();

        float renderYaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        float renderPitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());

        // Mob-style orientation: model's local -Z is the "head".
        // 180 - yaw faces it in the direction of travel.
        poseStack.mulPose(Axis.YP.rotationDegrees(180f - renderYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(renderPitch));

        // Bring the model's bone pivot down to the entity origin.
        // Y is in pixels/16, so 11.46 becomes ~0.72 blocks.
        poseStack.translate(-0.02f, -0.72f, 0.15f);

        float age = entity.tickCount + partialTick;
        this.model.setupAnim(entity, 0f, 0f, age, 0f, 0f);

        var consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, buffer, light);
    }
}