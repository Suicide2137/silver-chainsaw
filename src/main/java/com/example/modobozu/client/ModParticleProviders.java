package com.example.modobozu.client;

import com.example.modobozu.particle.HoofprintParticle;
import com.example.modobozu.ModObozu;
import com.example.modobozu.particle.ModParticles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = ModObozu.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModParticleProviders {

    @SubscribeEvent
    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.HOOFPRINT.get(), HoofprintParticle.Provider::new);
    }
}