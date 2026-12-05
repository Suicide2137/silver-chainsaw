package com.example.modobozu.sound;

import com.example.modobozu.ModObozu;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, ModObozu.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> MENU_1 = register("menu_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> MENU_2 = register("menu_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> MENU_3 = register("menu_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> FREDDY_NOSE = register("freddy_nose");
    public static final DeferredHolder<SoundEvent, SoundEvent> FREDDY_SCREAM = register("freddy_scream");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, name)));
    }
}