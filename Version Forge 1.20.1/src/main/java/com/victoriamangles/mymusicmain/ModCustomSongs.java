package com.victoriamangles.mymusicmain;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Liest die Nutzer-Config config/MyMusic/MainMusic/MainMusicSongs.txt ein, in der Spieler
 * selbst Songnamen und -laengen fuer Disc6 bis Disc100 eintragen koennen.
 *
 * Format der Datei:
 * // Kommentarzeilen beginnen mit //
 * Aktive Discs: 20
 * Disc6: Mein Song | 245
 * Disc7: Noch einer | 180
 *
 * "Aktive Discs" bestimmt, wie viele der Slots (ab Disc6) im Creative-Tab
 * angezeigt werden - unabhaengig davon sind trotzdem IMMER alle 100 Items
 * registriert (Welt-Sicherheit: Registry-Groesse aendert sich nie durch
 * Config-Aenderungen).
 */
public class ModCustomSongs {

    private static final Pattern DISC_LINE = Pattern.compile(
            "^Disc(\\d+):\\s*(.+?)\\s*\\|\\s*(\\d+)\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern ACTIVE_LINE = Pattern.compile(
            "^Aktive Discs:\\s*(\\d+)\\s*$", Pattern.CASE_INSENSITIVE);

    public static final Map<Integer, String> NAMES = new HashMap<>();
    public static final Map<Integer, Integer> LENGTHS = new HashMap<>();
    public static int activeCount = 95; // Standard: alle 95 anzeigen, falls nichts anderes konfiguriert

    private static Path getConfigFile() {
        return FMLPaths.CONFIGDIR.get().resolve("MyMusic/MainMusic/MainMusicSongs.txt");
    }

    /**
     * Legt die Datei mit einer Beispiel-Vorlage an, falls sie noch nicht existiert.
     */
    public static void ensureConfigExists() {
        Path path = getConfigFile();
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path.getParent());
                String template = """
                        // MyMusic - Main Music - Eigene Tracks
                        // Format: DiscX: Songname | Laenge in Sekunden
                        // X kann zwischen 6 und 100 liegen (Disc1-5 sind fest vorgegeben)
                        //
                        // Wie viele der Discs (ab Disc6) sollen im Creative-Tab sichtbar sein?
                        Aktive Discs: 20
                        //
                        // Deine Discs (Beispiele, gerne anpassen/ergaenzen):
                        Disc6: Mein Song | 245
                        Disc7: Noch einer | 180
                        """;
                Files.writeString(path, template);
            }
        } catch (IOException e) {
            System.err.println("[MyMusicMain] Konnte Songs-Config nicht anlegen: " + e.getMessage());
        }
    }

    /**
     * Liest die Config-Datei ein. MUSS vor der Item-Registrierung aufgerufen werden,
     * da die Song-Laengen direkt in die RecordItem-Konstruktion einfliessen.
     */
    public static void load() {
        ensureConfigExists();
        Path path = getConfigFile();

        NAMES.clear();
        LENGTHS.clear();

        try {
            // Tolerantes Einlesen: Notepad speichert manchmal mit BOM oder in ANSI.
            // readAllLines() wuerde bei ungueltigem UTF-8 komplett abbrechen und
            // ALLE Songs verwerfen - daher selbst dekodieren (ungueltige Zeichen
            // werden ersetzt statt zum Abbruch zu fuehren).
            String content = new String(Files.readAllBytes(path), java.nio.charset.StandardCharsets.UTF_8);
            if (content.startsWith("\uFEFF")) {
                content = content.substring(1);
            }
            List<String> lines = java.util.Arrays.asList(content.split("\\r?\\n"));
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("//")) {
                    continue;
                }

                Matcher activeMatcher = ACTIVE_LINE.matcher(line);
                if (activeMatcher.matches()) {
                    activeCount = Integer.parseInt(activeMatcher.group(1));
                    continue;
                }

                Matcher discMatcher = DISC_LINE.matcher(line);
                if (discMatcher.matches()) {
                    int discNumber = Integer.parseInt(discMatcher.group(1));
                    String name = discMatcher.group(2).trim();
                    int length = Integer.parseInt(discMatcher.group(3));

                    if (discNumber >= 6 && discNumber <= 100) {
                        NAMES.put(discNumber, name);
                        LENGTHS.put(discNumber, length);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[MyMusicMain] Konnte Songs-Config nicht lesen: " + e.getMessage());
        }
    }
}
