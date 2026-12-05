package com.example.modobozu;

import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModObozu.MODID);

    public static final Supplier<AttachmentType<Integer>> SKIN_STAGE =
            ATTACHMENT_TYPES.register("skin_stage",
                    () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());

    public static final Supplier<AttachmentType<Integer>> REGROW_TIMER =
            ATTACHMENT_TYPES.register("regrow_timer",
                    () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());

    public static final Supplier<AttachmentType<Integer>> GRUDGE_COUNT =
            ATTACHMENT_TYPES.register("grudge_count",
                    () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());

    public static final Supplier<AttachmentType<String>> SKINNER_UUID =
            ATTACHMENT_TYPES.register("skinner_uuid",
                    () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).build());

    public static final Supplier<AttachmentType<Integer>> TOTAL_SKINS =
            ATTACHMENT_TYPES.register("total_skins",
                    () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());

    public static final Supplier<AttachmentType<Boolean>> BOSS_SUMMONED =
            ATTACHMENT_TYPES.register("boss_summoned",
                    () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());

    // UUID of the player who summoned this boss.
    public static final Supplier<AttachmentType<String>> BOSS_SUMMONER =
            ATTACHMENT_TYPES.register("boss_summoner",
                    () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).build());

    // Per-player damage dealt to this boss.
    public static final Supplier<AttachmentType<Map<String, Float>>> BOSS_DAMAGE_MAP =
            ATTACHMENT_TYPES.register("boss_damage_map",
                    () -> AttachmentType.<Map<String, Float>>builder(() -> new HashMap<String, Float>())
                            .serialize(Codec.unboundedMap(Codec.STRING, Codec.FLOAT))
                            .build());

    public static final Supplier<AttachmentType<Integer>> THERMOREGULATOR_COOLDOWN =
            ATTACHMENT_TYPES.register("thermoregulator_cooldown",
                    () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());
}