package com.victoriamangles.mymusicmain;

import net.minecraftforge.fml.common.Loader;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** config/MyMusic/MainMusic/MainMusicSongs.txt: names and lengths of the 95 free slots. */
public final class CustomSongs {

    private static final Pattern DISC = Pattern.compile("(?i)^Disc(\\d+):\\s*(.+?)\\s*\\|\\s*(\\d+)\\s*$");
    private static final Pattern ACTIVE = Pattern.compile("(?i)^Aktive Discs:\\s*(\\d+)\\s*$");
    private static final Map<Integer, String> NAMES = new HashMap<>();
    private static final Map<Integer, Integer> LENGTHS = new HashMap<>();
    private static int activeCount = 95;
    private static boolean loaded;

    private CustomSongs() {}

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        File file = new File(Loader.instance().getConfigDir(), "MyMusic/MainMusic/MainMusicSongs.txt");
        try {
            if (!file.exists()) {
                file.getParentFile().mkdirs();
                Files.write(file.toPath(), Arrays.asList("// DiscX: Name | seconds (X = 6..100)",
                        "Aktive Discs: 20", "Disc6: Mein Song | 245", "Disc7: Noch einer | 180"), StandardCharsets.UTF_8);
            }
            for (String raw : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                String line = raw.replace("\uFEFF", "").trim();
                Matcher active = ACTIVE.matcher(line);
                Matcher disc = DISC.matcher(line);
                if (active.matches()) {
                    activeCount = Integer.parseInt(active.group(1));
                } else if (disc.matches()) {
                    int number = Integer.parseInt(disc.group(1));
                    if (number >= 6 && number <= 100) {
                        NAMES.put(number, disc.group(2));
                        LENGTHS.put(number, Integer.parseInt(disc.group(3)));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[MyMusicMain] Could not read " + file + ": " + e.getMessage());
        }
    }

    public static String name(int number) {
        load();
        return NAMES.getOrDefault(number, "Empty Slot " + number);
    }

    public static int length(int number) {
        load();
        return LENGTHS.getOrDefault(number, 180);
    }

    public static boolean isActive(int number) {
        load();
        return number <= 5 + activeCount;
    }

    public static List<ItemDisc> activeDiscs() {
        List<ItemDisc> result = new ArrayList<>();
        for (int i = 0; i < CustomSongs.activeDiscs().size(); i++) {
            if (isActive(i + 1)) {
                result.add(CustomSongs.activeDiscs().get(i));
            }
        }
        return result;
    }
}
