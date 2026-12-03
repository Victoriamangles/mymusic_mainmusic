package com.victoriamangles.mymusicmain;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MyMusic.MODID);

    public static final Map<String, RegistryObject<Item>> ITEM_MAP = new HashMap<>();

    static {
        for (ModDiscs.DiscDefinition disc : ModDiscs.ALL) {
            // Laenge in SEKUNDEN: Der hier benutzte Vanilla-Konstruktor
            // RecordItem(int, SoundEvent, Properties, int lengthInSeconds) rechnet intern
            // selbst x20 in Ticks um (im Forge-47.4.2-Bytecode geprueft, 26.11.2026).
            // Nur der Supplier-Konstruktor erwartet Ticks. Daher hier KEIN x20.
            int lengthValue = disc.lengthInSeconds();
            RegistryObject<Item> item = ITEMS.register(disc.id(), () -> new RecordItem(
                    disc.comparatorOutput(),
                    ModSounds.SOUND_MAP.get(disc.id()).get(),
                    new Item.Properties()
                            .stacksTo(1)
                            .tab(ModCreativeTab.MYMUSIC_TAB)
                            .rarity(Rarity.RARE),
                    lengthValue
            ));
            ITEM_MAP.put(disc.id(), item);
        }
    }
}
