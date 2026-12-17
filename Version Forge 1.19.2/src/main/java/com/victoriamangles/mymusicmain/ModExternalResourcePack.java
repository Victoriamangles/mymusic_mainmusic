package com.victoriamangles.mymusicmain;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Registriert automatisch einen externen, FLACHEN Ordner fuer die Disc6-100
 * Audiodateien (config/MyMusic/MainMusic/Music/), OHNE dass der Spieler ein Resource
 * Pack manuell aktivieren muss.
 *
 * Erzeugt zusaetzlich DYNAMISCH:
 * - assets/minecraft/sounds.json (Ambient-Musik-Liste aus ModConfig)
 * - assets/mymusicmain/lang/en_us.json + de_de.json (Songnamen aus
 *   ModCustomSongs, damit Item-Anzeigenamen der Nutzer-Config folgen)
 */
@Mod.EventBusSubscriber(modid = MyMusic.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModExternalResourcePack {

    private static final String FOLDER_NAME = "MyMusic/MainMusic/Music";
    private static final String NAMESPACE = "mymusicmain";
    private static final String SOUND_PREFIX = "sounds/records/";

    private static final List<String> AMBIENT_SOUND_EVENTS = List.of(
            // Alle 19 biomspezifischen Overworld-Musikpools aus MC 1.20.1 (geprueft
            // gegen net.minecraft.sounds.SoundEvents, 26.11.2026). Bewusst OHNE den
            // generischen Pool "music.game" (Ebenen, Ozean, Savanne ...), damit
            // Tracks nicht in Mod-Dimensionen wie "The Great Below" laufen.
            "music.overworld.badlands",
            "music.overworld.bamboo_jungle",
            "music.overworld.cherry_grove",
            "music.overworld.deep_dark",
            "music.overworld.desert",
            "music.overworld.dripstone_caves",
            "music.overworld.flower_forest",
            "music.overworld.forest",
            "music.overworld.frozen_peaks",
            "music.overworld.grove",
            "music.overworld.jagged_peaks",
            "music.overworld.jungle",
            "music.overworld.lush_caves",
            "music.overworld.meadow",
            "music.overworld.old_growth_taiga",
            "music.overworld.snowy_slopes",
            "music.overworld.sparse_jungle",
            "music.overworld.stony_peaks",
            "music.overworld.swamp"
    );

    public static Path getExternalMusicFolder() {
        return FMLPaths.CONFIGDIR.get().resolve(FOLDER_NAME);
    }

    public static void ensureFolderExists() {
        try {
            Path folder = getExternalMusicFolder();
            if (!Files.exists(folder)) {
                Files.createDirectories(folder);
            }
            Path packMeta = folder.resolve("pack.mcmeta");
            if (!Files.exists(packMeta)) {
                Files.writeString(packMeta,
                        "{\"pack\":{\"pack_format\":9,\"description\":\"MyMusic Main Music external tracks\"}}");
            }
        } catch (IOException e) {
            System.err.println("[MyMusic] Konnte externen Musik-Ordner nicht anlegen: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public static void addPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }

        ensureFolderExists();
        Path folder = getExternalMusicFolder();
        if (!Files.isDirectory(folder)) {
            return;
        }

        event.addRepositorySource((consumer, constructor) -> {
            Pack pack = Pack.create("mymusicmain_external", true, () -> new FlatFolderPackResources(folder),
                    constructor, Pack.Position.TOP, PackSource.DEFAULT);
            if (pack != null) {
                consumer.accept(pack);
            }
        });
    }

    private static byte[] buildDynamicVanillaSoundsJson() {
        // Disc1-5 liegen im JAR, Disc6-100 nur, wenn die Datei im externen
        // Ordner wirklich vorhanden ist (sonst stumme Ambient-Slots).
        List<Integer> discNumbers = ModConfig.getBackgroundDiscs().stream()
                .filter(n -> n >= 1 && n <= 100)
                .filter(n -> n <= 5 || Files.exists(getExternalMusicFolder().resolve("disc" + n + ".ogg")))
                .distinct()
                .toList();

        String soundsArray = discNumbers.stream()
                .map(n -> "{\"name\":\"" + NAMESPACE + ":records/disc" + n + "\",\"stream\":true}")
                .collect(Collectors.joining(","));

        String eventsJson = AMBIENT_SOUND_EVENTS.stream()
                .map(event -> "\"" + event + "\":{\"replace\":false,\"sounds\":[" + soundsArray + "]}")
                .collect(Collectors.joining(","));

        return ("{" + eventsJson + "}").getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] buildDynamicLangJson() {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"itemGroup.mymusicmain\":\"MyMusic Main\",");

        boolean first = true;
        for (ModDiscs.DiscDefinition disc : ModDiscs.ALL) {
            String customName = ModDiscs.getDisplayName(disc.id());
            if (customName == null) {
                continue; // Disc1-5 nutzen die normale, statische lang-Datei
            }
            if (!first) {
                sb.append(",");
            }
            String escaped = customName.replace("\\", "\\\\").replace("\"", "\\\"");
            sb.append("\"item.").append(NAMESPACE).append(".").append(disc.id()).append("\":\"")
                    .append(escaped).append("\",");
            sb.append("\"item.").append(NAMESPACE).append(".").append(disc.id()).append(".desc\":\"")
                    .append(escaped).append("\",");
            sb.append("\"record.").append(NAMESPACE).append(".").append(disc.id()).append("\":\"")
                    .append(escaped).append("\"");
            first = false;
        }
        sb.append("}");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static class FlatFolderPackResources implements PackResources {

        private final Path root;

        FlatFolderPackResources(Path root) {
            this.root = root;
        }

        private Path resolve(ResourceLocation location) {
            if (!NAMESPACE.equals(location.getNamespace()) || !location.getPath().startsWith(SOUND_PREFIX)) {
                return null;
            }
            Path file = root.resolve(location.getPath().substring(SOUND_PREFIX.length()));
            return Files.exists(file) ? file : null;
        }

        private static boolean isVanillaSounds(ResourceLocation location) {
            return "minecraft".equals(location.getNamespace()) && location.getPath().equals("sounds.json");
        }

        @Override
        public InputStream getRootResource(String name) throws IOException {
            Path file = root.resolve(name);
            if (!Files.exists(file)) {
                throw new java.io.FileNotFoundException(name);
            }
            return Files.newInputStream(file);
        }

        @Override
        public InputStream getResource(PackType type, ResourceLocation location) throws IOException {
            if (type == PackType.CLIENT_RESOURCES) {
                if (isVanillaSounds(location)) {
                    return new ByteArrayInputStream(buildDynamicVanillaSoundsJson());
                }
                Path file = resolve(location);
                if (file != null) {
                    return Files.newInputStream(file);
                }
            }
            throw new java.io.FileNotFoundException(location.toString());
        }

        @Override
        public boolean hasResource(PackType type, ResourceLocation location) {
            return type == PackType.CLIENT_RESOURCES && (isVanillaSounds(location) || resolve(location) != null);
        }

        @Override
        public java.util.Collection<ResourceLocation> getResources(PackType type, String namespace, String path,
                                                                   java.util.function.Predicate<ResourceLocation> filter) {
            return java.util.List.of();
        }

        @Override
        public Set<String> getNamespaces(PackType type) {
            return type == PackType.CLIENT_RESOURCES ? Set.of(NAMESPACE, "minecraft") : Set.of();
        }

        @Override
        public <T> T getMetadataSection(MetadataSectionSerializer<T> serializer) throws IOException {
            try (InputStream stream = getRootResource("pack.mcmeta")) {
                return net.minecraft.server.packs.AbstractPackResources.getMetadataFromStream(serializer, stream);
            }
        }

        @Override
        public String getName() {
            return "mymusicmain_external";
        }

        @Override
        public void close() {
        }
    }
}
