package com.example.modobozu.client;

import com.example.modobozu.ModObozu;
import com.example.modobozu.animals.BossCowEntity;
import com.example.modobozu.client.model.CowBossModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BossCowRenderer extends MobRenderer<BossCowEntity, CowBossModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/entity/boss_cow.png");

    public BossCowRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CowBossModel(ctx.bakeLayer(ModModelLayers.BOSS_COW)), 1.0f);
    }

    @Override
    protected boolean shouldShowName(BossCowEntity entity) {
        return false;
    }

    @Override
    protected void scale(BossCowEntity entity, PoseStack poseStack, float partialTick) {
        // These three numbers shift the model relative to the hitbox.
        // Start at 0,0,0 and adjust in-game until the model sits centered.
        poseStack.translate(0.0f, 0.0f, -0.22f);
    }

    @Override
    public ResourceLocation getTextureLocation(BossCowEntity entity) {
        return TEXTURE;
    }

}