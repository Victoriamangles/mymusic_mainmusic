package com.victoriamangles.mymusicmain;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.HashMap;
import java.util.Map;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, MyMusic.MODID);

    public static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> SOUND_MAP = new HashMap<>();

    static {
        for (ModDiscs.DiscDefinition disc : ModDiscs.ALL) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MyMusic.MODID, disc.id());
            DeferredHolder<SoundEvent, SoundEvent> sound = SOUNDS.register(disc.id(),
                    () -> SoundEvent.createVariableRangeEvent(id));
            SOUND_MAP.put(disc.id(), sound);
        }
    }
}
