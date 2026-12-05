package com.example.modobozu.particle;

import com.example.modobozu.ModObozu;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, ModObozu.MODID);

    public static final DeferredHolder<ParticleType<?>, ParticleType<HoofprintParticleOptions>> HOOFPRINT =
            PARTICLE_TYPES.register("hoofprint", () -> new ParticleType<>(false) {
                @Override
                public MapCodec<HoofprintParticleOptions> codec() {
                    return HoofprintParticleOptions.CODEC;
                }

                @Override
                public StreamCodec<? super RegistryFriendlyByteBuf, HoofprintParticleOptions> streamCodec() {
                    return HoofprintParticleOptions.STREAM_CODEC;
                }
            });
}