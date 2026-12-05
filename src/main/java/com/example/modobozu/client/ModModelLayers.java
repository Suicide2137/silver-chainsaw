package com.example.modobozu.client;

import com.example.modobozu.ModObozu;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public class ModModelLayers {

    public static final ModelLayerLocation BOSS_COW = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "boss_cow"),
            "main"
    );

    public static final ModelLayerLocation HAMMER_PROJECTILE = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "hammer_projectile"),
            "main"
    );
}