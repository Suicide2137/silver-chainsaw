package com.example.modobozu.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record HoofprintParticleOptions(float yaw, int textureIndex) implements ParticleOptions {

    public static final MapCodec<HoofprintParticleOptions> CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.FLOAT.fieldOf("yaw").forGetter(HoofprintParticleOptions::yaw),
                    Codec.INT.fieldOf("texture_index").forGetter(HoofprintParticleOptions::textureIndex)
            ).apply(instance, HoofprintParticleOptions::new));

    public static final StreamCodec<ByteBuf, HoofprintParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT, HoofprintParticleOptions::yaw,
                    ByteBufCodecs.VAR_INT, HoofprintParticleOptions::textureIndex,
                    HoofprintParticleOptions::new
            );

    @Override
    public ParticleType<?> getType() {
        return ModParticles.HOOFPRINT.get();
    }
}