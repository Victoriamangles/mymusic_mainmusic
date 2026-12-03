package com.victoriamangles.mymusicmain;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;

/** Disc items; sound, length and comparator value come from data/mymusicmain/jukebox_song. */
public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MyMusic.MODID);

    public static final Map<String, DeferredItem<Item>> ITEM_MAP = new HashMap<>();

    static {
        for (ModDiscs.DiscDefinition disc : ModDiscs.ALL) {
            ResourceKey<JukeboxSong> song = ResourceKey.create(Registries.JUKEBOX_SONG,
                    ResourceLocation.fromNamespaceAndPath(MyMusic.MODID, disc.id()));
            ITEM_MAP.put(disc.id(), ITEMS.register(disc.id(), () -> new Item(
                    new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.RARE)
                            .jukeboxPlayable(song))));
        }
    }
}
