package com.victoriamangles.mymusicmain;

import java.util.ArrayList;
import java.util.List;

/**
 * Zentrale Disc-Liste fuer Main Music.
 * Disc1-5: fest vorgegeben, eigene Tracks des Autors (DjNeratops), Audio im JAR.
 * Disc6-100: Platzhaetzer, werden zur Laufzeit durch ModCustomSongs.NAMES/LENGTHS
 * ueberschrieben, falls der Spieler in der Config dazu was eingetragen hat.
 */
public class ModDiscs {

    public record DiscDefinition(
            String id,
            int comparatorOutput,
            int lengthInSeconds
    ) {}

    public static final List<DiscDefinition> ALL = new ArrayList<>();

    static {
        // WICHTIG: Songs-Config MUSS vor dem Aufbau dieser Liste geladen sein,
        // da die Laengen der Discs 6-100 direkt daraus uebernommen werden.
        ModCustomSongs.load();

        // ==================== 5 FESTE DISCS (eigene Tracks von DjNeratops) ====================
        ALL.add(new DiscDefinition("disc1", 11, 267)); // Lost In Space - DjNeratops feat. KidOfVibration (266.9s)
        ALL.add(new DiscDefinition("disc2", 12, 271)); // Lost in Space Vol.2 (270.2s)
        ALL.add(new DiscDefinition("disc3", 13, 289)); // Lost in Space Vol.3 (288.1s)
        ALL.add(new DiscDefinition("disc4", 14, 310)); // Lost in Space Vol.4 (Prototyp) (309.1s)
        ALL.add(new DiscDefinition("disc5", 15, 202)); // Raid Death (201.2s)

        // ==================== 95 KONFIGURIERBARE DISCS ====================
        for (int i = 6; i <= 100; i++) {
            int comparator = ((i - 6) % 15) + 1;
            int length = ModCustomSongs.LENGTHS.getOrDefault(i, 180); // Standard: 180s falls nichts eingetragen
            ALL.add(new DiscDefinition("disc" + i, comparator, length));
        }
    }

    /**
     * Anzeigename fuer eine Disc - feste Discs nutzen die lang-Datei ganz normal,
     * konfigurierbare Discs nutzen den Namen aus der Nutzer-Config (falls vorhanden).
     */
    public static String getDisplayName(String discId) {
        int number = Integer.parseInt(discId.substring(4));
        if (number <= 5) {
            return null; // signalisiert: normale lang-Datei nutzen
        }
        return ModCustomSongs.NAMES.getOrDefault(number, "Empty Slot " + number);
    }

    public static boolean isActiveSlot(String discId) {
        int number = Integer.parseInt(discId.substring(4));
        if (number <= 5) {
            return true;
        }
        return number <= 5 + ModCustomSongs.activeCount;
    }
}
