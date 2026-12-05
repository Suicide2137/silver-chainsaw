package com.example.modobozu;

import com.example.modobozu.animals.BossCowEntity;
import com.example.modobozu.animals.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

@EventBusSubscriber(modid = ModObozu.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModAttributeEvents {

    // Register the boss's own attribute set (from BossCowEntity.createAttributes).
    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ModEntities.BOSS_COW.get(), BossCowEntity.createAttributes().build());
    }

    // Patch ATTACK_DAMAGE onto vanilla cows so vengeful ones can hit.
    @SubscribeEvent
    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        event.add(EntityType.COW, Attributes.ATTACK_DAMAGE, 2.0);
    }
}