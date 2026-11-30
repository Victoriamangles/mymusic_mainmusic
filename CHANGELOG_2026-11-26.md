# MyMusic – Korrekturen vom 26.11.2026

Gilt für alle drei Projekte (Privat 1.5, Official 1.2, Main Music 1.0). Die Versionsnummern bleiben gleich, weil keine der Versionen bisher veröffentlicht oder bestätigt war.
Alle drei Projekte wurden nach den Änderungen erfolgreich gebaut. **Im Spiel sind die Änderungen noch nicht getestet.**

## Alle drei Mods
- **Hintergrundmusik in viel mehr Biomen:** statt 9 jetzt alle 19 biomspezifischen Overworld-Musikpools von 1.20.1. Neu dazu: Badlands, Bambusdschungel, Kirschhain, Wüste, Blumenwald, Wald, Dschungel, Wiese, Alte Taiga, Lichter Dschungel. `music.game` bleibt weiterhin bewusst weg (Schutz für „The Great Below“).
- **Streaming für alle Discs** (`"stream": true` in sounds.json): Lange Tracks werden beim Abspielen nicht mehr komplett in den Arbeitsspeicher geladen, so wie es auch die Vanilla-Discs machen. Das verhindert Ruckler und Speicherspitzen.
- **Ambient-Liste sicher auslesen:** Ist die Forge-Config beim frühen Laden noch nicht bereit, liest die Mod den Wert direkt aus der .toml-Datei, statt abzustürzen.
- **Java-Pfad** in `gradle.properties` auf das vorhandene JDK 17 gesetzt (`C:\Users\666\.gradle\jdks\eclipse_adoptium-17-amd64-windows\jdk-17.0.18+8`). Der alte Adoptium-Pfad existiert auf dem PC nicht mehr.
- `gradlew.bat` hat jetzt Windows-Zeilenenden (CRLF).
- Code-Kommentar zur Disc-Länge berichtigt: Sekunden sind schlicht Vanilla-Verhalten. Der benutzte `RecordItem`-Konstruktor rechnet intern selbst ×20, das ist keine Eigenheit von MC Eternal 2. Am Verhalten ändert sich nichts.

## Official 1.2 + Main Music 1.0
- **Auto-Stop-Fehler behoben:** Wurde eine Disc vor Ablauf manuell getauscht, warf der alte Timer die neue Disc zu früh aus. Jetzt wird der alte Timer verworfen, und vor dem Auswerfen wird geprüft, ob noch dieselbe Disc drin liegt.
- Auto-Stop wirft jetzt über `popOutRecord()` aus, also genau wie beim Rechtsklick. Ein FakePlayer ist nicht mehr nötig. Die Timer werden beim Beenden der Welt geleert.
- Ambient nutzt nur Discs, deren Audiodatei wirklich vorhanden ist (keine „missing sound“-Warnungen, keine stummen Ambient-Slots).

## Nur Official 1.2
- `DiscLengths.txt` wird tolerant gelesen (BOM, ANSI/Notepad mit Umlauten). Vorher konnte ein einziges Sonderzeichen alle eingestellten Längen verwerfen.
- Config-Kommentare auf **Englisch** umgestellt.
- `mods.toml`: Die Lizenz lautet jetzt „All Rights Reserved“ statt „Private Use Only“, und die Beschreibung nennt Ordner, Loot und Auto-Stop.
- Hinweis: Bestehende `mymusic-common.toml` behalten ihre Werte. Die neuen englischen Kommentare erscheinen erst, wenn die Datei gelöscht und neu erzeugt wird.

## Nur Privat 1.5
- **Die 40 Songs liegen jetzt wirklich im Projekt** (`assets/mymusic/sounds/records/disc1–40.ogg`, alle Mono). Vorher war der Ordner leer, und die JAR wäre stumm gewesen.

---

## Official 1.2 – changelog (EN, for CurseForge/GitHub)
- Background music now plays in all 19 biome-specific Overworld music pools (forests, deserts, jungles, badlands, cherry grove, meadow, old growth taiga, mountains, caves, swamp).
- Only background discs whose .ogg exists in `config/MyMusic/Music/` are used.
- All discs are streamed (`"stream": true`), so long tracks no longer load fully into memory.
- Fixed: auto-stop could eject a newly inserted disc too early if the previous one was swapped manually.
- `DiscLengths.txt` is read more tolerantly (BOM / ANSI encoding no longer discards all lengths).
- Config comments are now in English.
