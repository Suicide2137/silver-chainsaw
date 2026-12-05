package com.example.modobozu;

import com.example.modobozu.animals.CowSkinSyncPayload;
import com.example.modobozu.animals.ModEntities;
import com.example.modobozu.item.ModItems;
import com.example.modobozu.particle.ModParticles;
import com.example.modobozu.sound.ModSounds;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;


@Mod(ModObozu.MODID)
public class ModObozu {
    public static final String MODID = "modobozu";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ModObozu(IEventBus modEventBus, ModContainer modContainer) {
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);

        // ONLY load TAN features if Tough As Nails is installed!
        if (ModList.get().isLoaded("toughasnails")) {
            ModEventsTANCompat.registerTANModifiers();
            NeoForge.EVENT_BUS.register(ModEventsTANCompat.class);
        }

        modEventBus.addListener(ModEvents::modifyComponents);
        modEventBus.addListener(this::registerNetworking);

        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
    }

    private void registerNetworking(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1.0.0");
        registrar.playToClient(
                CowSkinSyncPayload.TYPE,
                CowSkinSyncPayload.STREAM_CODEC,
                CowSkinSyncPayload::handleClient
        );
    }
}