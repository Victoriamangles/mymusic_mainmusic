# MyMusic - Main Music (V1.1)

Forge und NeoForge, Minecraft 1.12.2 – 26.3 | modid: `mymusicmain` | Version 1.1
Autor: Victoriamangles

100 Music Disc Slots: 5 fest vorgegeben, 95 vom Spieler frei konfigurierbar
(Name, Laenge, Audiodatei). Laeuft parallel zu MyMusic Official/Privat
(eigener Modid, Namespace und eigener Config-Ordner `config/MyMusic/MainMusic/`).

**Neu in 1.1:** Eigener Ordner `config/MyMusic/MainMusic/` für Musik, `MainMusicSongs.txt` und Config. Beim Update die Dateien aus `config/MyMusic/Music/` und `config/MyMusic/MainMusicSongs.txt` dorthin verschieben; der alte Ordner wird nicht mehr gelesen. So kann die Official-Mod nie Dateien der Main Music abspielen.

## Versionen
Jeder Ordner `Version <Loader> <Minecraft>` ist ein vollständiges Projekt. Jede JAR passt nur zu genau dieser
Minecraft-Version und diesem Loader. NeoForge 1.20.1 kann die Forge-1.20.1-JAR nutzen.
Die Main-Music-JARs liegen nicht im Repository (je ca. 14 MB): selbst bauen, siehe unten.

| Minecraft | Forge | NeoForge |
|---|:-:|:-:|
| 26.3 | ✔ | ✔ |
| 26.2 | ✔ | ✔ |
| 26.1.2 | ✔ | ✔ |
| 1.21.11 | ✔ | ✔ |
| 1.21.10 | ✔ | ✔ |
| 1.21.9 | ✔ | ✔ |
| 1.21.8 | ✔ | ✔ |
| 1.21.7 | ✔ | ✔ |
| 1.21.6 | ✔ | ✔ |
| 1.21.5 | ✔ | ✔ |
| 1.21.4 | ✔ | ✔ |
| 1.21.3 | ✔ | ✔ |
| 1.21.1 | ✔ | ✔ |
| 1.21 | ✔ | ✔ |
| 1.20.6 | ✔ | ✔ |
| 1.20.4 | ✔ | ✔ |
| 1.20.3 | ✔ | – |
| 1.20.2 | ✔ | – |
| 1.20.1 | ✔ | – |
| 1.20 | ✔ | – |
| 1.19.4 | ✔ | – |
| 1.19.3 | ✔ | – |
| 1.19.2 | ✔ | – |
| 1.19.1 | ✔ | – |
| 1.19 | ✔ | – |
| 1.12.2 | ✔ | – |

**Teststand:** Welt-Test (Jukebox, Truhen-Loot, Mob-Drops, ab 1.21 auch eigene Songlänge) bestanden mit
Forge 1.19.2, 1.20.4, 1.21.1, 1.21.11, 26.3 und NeoForge 1.20.6, 1.21.1, 1.21.11, 26.3. Alle anderen Versionen sind
gebaut, aber noch nicht getestet. Ton, Hintergrundmusik und Auto-Stop sind in den neuen Versionen noch ungeprüft.

**Besonderheiten**
- Ab 1.21 legt die Mod aus `MainMusicSongs.txt` automatisch ein Datenpaket unter `config/MyMusic/MainMusic/generated_songs` an.
- 1.12.2: Config-Datei `mymusicmain-common.cfg`, Hintergrundmusik über die allgemeine Spielmusik, Komparatorwert wie Vanilla.

## Enthalten
- Disc1-5 (fest): eigene Tracks des Autors (DjNeratops), Audio ist im JAR enthalten:
 ```
  1 Lost In Space (feat. KidOfVibration), 
  2 Lost in Space Vol.2, 
  3 Lost in Space Vol.3,
  4 Lost in Space Vol.4 (Prototyp), 
  5 Raid Death
```
- Disc6-100 (95 Slots): Name + Laenge aus `MainMusicSongs.txt`, Audio vom Spieler
- Loot-Kisten (20 %), Mob-Drops (0.2 %), konfigurierbare Ambient-Musik-Liste
- Erzwungener Stopp nach Ablauf der eingestellten Laenge (abschaltbar)
- Laenge wird als SEKUNDEN gerechnet (kein x20) - bestaetigter Fix aus Official 1.2

## Fuer Spieler

### 1. Songs benennen
Datei: `.minecraft/config/MyMusic/MainMusic/MainMusicSongs.txt`
(wird beim ersten Start mit Beispielen angelegt)

```
// Kommentarzeilen beginnen mit //
Aktive Discs: 20
Disc6: Mein Song | 245
Disc7: Noch einer | 180
```
- `Aktive Discs: N` = wie viele Slots ab Disc6 im Creative-Tab sichtbar sind
  und in Kisten/Drops vorkommen (N=20 -> Disc6 bis Disc25)
- `DiscX: Name | Sekunden` mit X zwischen 6 und 100
- Die Laenge MUSS zur echten Laenge deiner Audiodatei passen
- Nicht eingetragene Slots heissen "Empty Slot X"
- Aenderungen greifen nach einem Neustart des Spiels

### 2. Audiodateien
Ordner: `.minecraft/config/MyMusic/MainMusic/Music/` (wird automatisch angelegt)
Mono-OGG, passend zur Nummer: `disc6.ogg`, `disc7.ogg`, ...
Konvertieren: `ffmpeg -i song.mp3 -map 0:a:0 -ac 1 -c:a libvorbis -q:a 6 disc6.ogg`
(Stereo-Dateien ignorieren den Lautstaerke-Regler! Dateien mit Cover-Bild
/ Video-Datenstrom bleiben stumm - `-map 0:a:0` entfernt ihn.)

### 3. Weitere Einstellungen
Datei: `.minecraft/config/MyMusic/MainMusic/mymusicmain-common.toml`
- Loot-Kisten / Mob-Drops: an/aus, Chance, betroffene Loot-Tables
- `ambient_music.background_music_discs`: welche Disc-Nummern zusaetzlich als
  normale Hintergrundmusik laufen
- `playback.auto_stop_enabled`: erzwungener Stopp nach Ablauf der Laenge
  (false = Vanilla-Verhalten, Disc bleibt in der Jukebox)

## Fuer den Modautor (Build)
1. Den Ordner der gewuenschten Version oeffnen (die Audiodateien fuer Disc1-5 liegen unter
   `src/main/resources/assets/mymusicmain/sounds/records/`).
2. `JAVA_HOME` auf das passende JDK setzen, dann `gradlew.bat build`.
3. Die JAR liegt danach in `build/libs/`.

| Minecraft | Java to build and play |
|---|---|
| 1.12.2 | 8 |
| 1.19 – 1.20.4 | 17 |
| 1.20.6 – 1.21.11 | 21 |
| 26.x | 25 |

## Technische Hinweise
- Es werden IMMER alle 100 Items registriert (Registry-Sicherheit fuer
  bestehende Welten). "Aktive Discs" steuert nur Sichtbarkeit/Loot.
- Songnamen werden zur Laufzeit als Lang-Datei in ein automatisch angemeldetes
  Resource Pack geschrieben (kein manuelles Aktivieren noetig).
- Texturen: disc1-40 sind die fertigen Texturen. disc41-100 sind aus diesen
  Vorlagen abgeleitet (6 Stile x 10 Labelfarben): Stil = (Nr-41) % 6 ->
  grau, dunkelrot, weiss, blau, schwarz/Weissrand, tuerkis (Basis disc1, 7, 13,
  18, 21, 27); Labelfarbe = (Nr-41) // 6. Nur das 5x3-Pixel-Label ist anders.
