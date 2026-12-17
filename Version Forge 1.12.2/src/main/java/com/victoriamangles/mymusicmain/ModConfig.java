package com.victoriamangles.mymusicmain;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Loader;

import java.io.File;

/** config/MyMusic/MainMusic/mymusicmain-common.cfg */
public final class ModConfig {

    public static boolean lootEnabled = true;
    public static double lootChance = 0.2;
    public static String[] lootTables = {
            "minecraft:chests/simple_dungeon", "minecraft:chests/abandoned_mineshaft",
            "minecraft:chests/stronghold_corridor", "minecraft:chests/stronghold_crossing",
            "minecraft:chests/stronghold_library", "minecraft:chests/jungle_temple",
            "minecraft:chests/desert_pyramid", "minecraft:chests/woodland_mansion",
            "minecraft:chests/nether_bridge", "minecraft:chests/village_blacksmith"};
    public static boolean mobEnabled = true;
    public static double mobChance = 0.002;
    public static int[] backgroundDiscs = {1, 2, 3, 4, 5};
    public static boolean autoStop = true;

    private static boolean loaded;

    private ModConfig() {}

    public static File musicFolder() {
        return new File(Loader.instance().getConfigDir(), "MyMusic/MainMusic/Music");
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        Configuration c = new Configuration(new File(Loader.instance().getConfigDir(), "MyMusic/MainMusic/mymusicmain-common.cfg"));
        c.load();
        lootEnabled = c.get("loot_chests", "enabled", lootEnabled, "Discs in loot chests?").getBoolean();
        lootChance = c.get("loot_chests", "chance", lootChance, "Chance per chest (0.0-1.0)", 0.0, 1.0).getDouble();
        lootTables = c.get("loot_chests", "tables", lootTables, "Loot table IDs").getStringList();
        mobEnabled = c.get("mob_drops", "enabled", mobEnabled, "Rare drops from hostile mobs?").getBoolean();
        mobChance = c.get("mob_drops", "chance", mobChance, "Chance per kill (0.0-1.0)", 0.0, 1.0).getDouble();
        backgroundDiscs = c.get("ambient_music", "background_music_discs", backgroundDiscs,
                "Disc numbers that also play as background music (only if the .ogg exists)").getIntList();
        autoStop = c.get("playback", "auto_stop_enabled", autoStop, "Eject the disc when the song is over").getBoolean();
        if (c.hasChanged()) {
            c.save();
        }
    }
}
