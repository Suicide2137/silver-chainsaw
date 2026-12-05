package com.example.modobozu.animals;

import com.example.modobozu.ModObozu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ModObozu.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<BossCowEntity>> BOSS_COW =
            ENTITY_TYPES.register("boss_cow", () -> EntityType.Builder
                    .of(BossCowEntity::new, MobCategory.MONSTER)
                    .sized(2.7f, 3.7f)
                    .clientTrackingRange(12)
                    .build("boss_cow"));

    public static final DeferredHolder<EntityType<?>, EntityType<HammerProjectile>> HAMMER_PROJECTILE =
            ENTITY_TYPES.register("hammer_projectile", () -> EntityType.Builder
                    .<HammerProjectile>of(HammerProjectile::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("hammer_projectile"));
}