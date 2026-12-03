package com.victoriamangles.mymusicmain;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;

/** Disc items; sound, length and comparator value come from data/mymusicmain/jukebox_song. */
public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MyMusic.MODID);

    public static final Map<String, RegistryObject<Item>> ITEM_MAP = new HashMap<>();

    static {
        for (ModDiscs.DiscDefinition disc : ModDiscs.ALL) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MyMusic.MODID, disc.id());
            ResourceKey<JukeboxSong> song = ResourceKey.create(Registries.JUKEBOX_SONG, id);
            ITEM_MAP.put(disc.id(), ITEMS.register(disc.id(), () -> new Item(
                    new Item.Properties()
                            .setId(ResourceKey.create(Registries.ITEM,
                            id))
                            .stacksTo(1)
                            .rarity(Rarity.RARE)
                            .jukeboxPlayable(song))));
        }
    }
}
