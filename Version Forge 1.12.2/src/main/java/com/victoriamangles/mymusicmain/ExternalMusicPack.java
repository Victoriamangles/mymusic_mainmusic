package com.victoriamangles.mymusicmain;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.MetadataSerializer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Serves config/MyMusic/MainMusic/Music/discN.ogg and adds background discs to the game music pool. */
public class ExternalMusicPack implements IResourcePack {

    private static final String PREFIX = "sounds/records/";

    public static void install() {
        File folder = ModConfig.musicFolder();
        if (!folder.isDirectory() && !folder.mkdirs()) {
            System.err.println("[MyMusic] Could not create " + folder);
            return;
        }
        List<IResourcePack> packs = ObfuscationReflectionHelper.getPrivateValue(
                Minecraft.class, Minecraft.getMinecraft(), "field_110449_ao");
        packs.add(new ExternalMusicPack());
    }

    private static File soundFile(ResourceLocation location) {
        if (!"mymusicmain".equals(location.getResourceDomain()) || !location.getResourcePath().startsWith(PREFIX)) {
            return null;
        }
        File file = new File(ModConfig.musicFolder(), location.getResourcePath().substring(PREFIX.length()));
        return file.isFile() && !file.getName().matches("disc[1-5]\\.ogg") ? file : null;
    }

    private static boolean isVanillaSounds(ResourceLocation location) {
        return "minecraft".equals(location.getResourceDomain()) && "sounds.json".equals(location.getResourcePath());
    }

    private static byte[] vanillaSounds() {
        ModConfig.load();
        StringBuilder sounds = new StringBuilder();
        for (int n : ModConfig.backgroundDiscs) {
            if ((n >= 1 && n <= 5) || new File(ModConfig.musicFolder(), "disc" + n + ".ogg").isFile()) {
                if (sounds.length() > 0) {
                    sounds.append(',');
                }
                sounds.append("{\"name\":\"mymusicmain:records/disc").append(n).append("\",\"stream\":true}");
            }
        }
        return ("{\"music.game\":{\"sounds\":[" + sounds + "]}}").getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public InputStream getInputStream(ResourceLocation location) throws IOException {
        if (isVanillaSounds(location)) {
            return new ByteArrayInputStream(vanillaSounds());
        }
        File file = soundFile(location);
        if (file == null) {
            throw new FileNotFoundException(location.toString());
        }
        return new FileInputStream(file);
    }

    @Override
    public boolean resourceExists(ResourceLocation location) {
        return isVanillaSounds(location) || soundFile(location) != null;
    }

    @Override
    public Set<String> getResourceDomains() {
        return new HashSet<>(Arrays.asList("mymusicmain", "minecraft"));
    }

    @Override
    public <T extends IMetadataSection> T getPackMetadata(MetadataSerializer serializer, String section) {
        return null;
    }

    @Override
    public BufferedImage getPackImage() throws IOException {
        throw new FileNotFoundException("pack.png");
    }

    @Override
    public String getPackName() {
        return "MyMusic External Tracks";
    }
}
