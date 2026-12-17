package com.victoriamangles.mymusicmain;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Arrays;
import java.util.List;

public class ModConfig {

    public static final ForgeConfigSpec COMMON_SPEC;

    public static final ForgeConfigSpec.BooleanValue LOOT_CHEST_ENABLED;
    public static final ForgeConfigSpec.DoubleValue LOOT_CHEST_CHANCE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> LOOT_CHEST_TABLES;

    public static final ForgeConfigSpec.BooleanValue MOB_DROP_ENABLED;
    public static final ForgeConfigSpec.DoubleValue MOB_DROP_CHANCE;

    public static final ForgeConfigSpec.ConfigValue<List<? extends Integer>> BACKGROUND_MUSIC_DISCS;

    public static final ForgeConfigSpec.BooleanValue AUTO_STOP_ENABLED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("loot_chests");

        LOOT_CHEST_ENABLED = builder
                .comment("Should MyMusic discs be able to appear in loot chests (dungeons, mineshafts, etc.)?")
                .define("enabled", true);

        LOOT_CHEST_CHANCE = builder
                .comment("Chance (0.0 to 1.0) that an affected chest contains ONE random disc.",
                        "0.2 = 20% chance per chest. Only relevant if 'enabled' is true.")
                .defineInRange("chance", 0.2, 0.0, 1.0);

        LOOT_CHEST_TABLES = builder
                .comment("List of loot table IDs in which discs can appear.")
                .defineList("tables", Arrays.asList(
                        "minecraft:chests/simple_dungeon",
                        "minecraft:chests/abandoned_mineshaft",
                        "minecraft:chests/stronghold_corridor",
                        "minecraft:chests/stronghold_crossing",
                        "minecraft:chests/stronghold_library",
                        "minecraft:chests/jungle_temple",
                        "minecraft:chests/desert_pyramid",
                        "minecraft:chests/woodland_mansion",
                        "minecraft:chests/ancient_city",
                        "minecraft:chests/bastion_treasure",
                        "minecraft:chests/nether_bridge",
                        "minecraft:chests/shipwreck_treasure",
                        "minecraft:chests/buried_treasure",
                        "minecraft:chests/village/village_desert_house",
                        "minecraft:chests/village/village_plains_house"
                ), obj -> obj instanceof String);

        builder.pop();

        builder.push("mob_drops");

        MOB_DROP_ENABLED = builder
                .comment("Should hostile mobs occasionally drop a disc on death?")
                .define("enabled", true);

        MOB_DROP_CHANCE = builder
                .comment("Chance (0.0 to 1.0) that a killed hostile mob drops ONE random disc.",
                        "0.002 = 0.2% chance per kill.")
                .defineInRange("chance", 0.002, 0.0, 1.0);

        builder.pop();

        builder.push("ambient_music");

        BACKGROUND_MUSIC_DISCS = builder
                .comment("Which disc numbers should ADDITIONALLY play as normal background music?",
                        "Enter only the number, e.g.: background_music_discs = [1, 4, 6, 12]",
                        "Only specific Overworld biome pools are used (not the generic 'music.game'",
                        "pool), to avoid unwanted frequent playback in modded dimensions.")
                .defineList("background_music_discs", Arrays.asList(
                        1, 2, 3, 4, 5
                ), obj -> obj instanceof Integer);

        builder.pop();

        builder.push("playback");

        AUTO_STOP_ENABLED = builder
                .comment("Force-stop: Once the length set for a disc (in MainMusicSongs.txt) has elapsed,",
                        "the jukebox ejects the disc automatically so the sound really stops.",
                        "Set to false to keep vanilla behaviour (disc stays inside until you take it out).")
                .define("auto_stop_enabled", true);

        builder.pop();

        COMMON_SPEC = builder.build();
    }

    /**
     * Ambient-Liste, die jederzeit sicher abgefragt werden kann. Ist die Forge-
     * Config noch nicht geladen (fruehes Resource-Laden), wird der Wert direkt
     * aus der .toml-Datei gelesen; klappt auch das nicht, gilt der Standard.
     */
    public static java.util.List<Integer> getBackgroundDiscs() {
        try {
            java.util.List<Integer> result = new java.util.ArrayList<>();
            for (Object o : BACKGROUND_MUSIC_DISCS.get()) {
                if (o instanceof Number n) {
                    result.add(n.intValue());
                }
            }
            return result;
        } catch (IllegalStateException notLoadedYet) {
            return readBackgroundDiscsFromFile();
        }
    }

    private static java.util.List<Integer> readBackgroundDiscsFromFile() {
        java.nio.file.Path path = net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().resolve("MyMusic/MainMusic/mymusicmain-common.toml");
        try {
            if (java.nio.file.Files.exists(path)) {
                String content = new String(java.nio.file.Files.readAllBytes(path), java.nio.charset.StandardCharsets.UTF_8);
                java.util.regex.Matcher m = java.util.regex.Pattern
                        .compile("background_music_discs\\s*=\\s*\\[([^\\]]*)\\]").matcher(content);
                if (m.find()) {
                    java.util.List<Integer> result = new java.util.ArrayList<>();
                    java.util.regex.Matcher num = java.util.regex.Pattern.compile("\\d+").matcher(m.group(1));
                    while (num.find()) {
                        result.add(Integer.parseInt(num.group()));
                    }
                    return result;
                }
            }
        } catch (java.io.IOException | NumberFormatException e) {
            System.err.println("[MyMusicMain] Could not read background_music_discs from config file: " + e.getMessage());
        }
        return new java.util.ArrayList<>(java.util.List.of(1, 2, 3, 4, 5));
    }
}
