package com.victoriamangles.mymusicmain;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

@Mod(modid = MyMusic.MODID, name = "MyMusic - Main Music", version = "1.0", acceptedMinecraftVersions = "[1.12.2]")
public class MyMusic {

    public static final String MODID = "mymusicmain";

    public static final List<ItemDisc> DISCS = new ArrayList<>();

    public static final CreativeTabs TAB = new CreativeTabs(MODID) {
        @Override
        @SideOnly(Side.CLIENT)
        public ItemStack getTabIconItem() {
            return new ItemStack(Items.RECORD_13);
        }
    };

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            ExternalMusicPack.install();
        }
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.load();
        MinecraftForge.EVENT_BUS.register(new ModLootDrops());
        MinecraftForge.EVENT_BUS.register(new ModJukeboxAutoStop());
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        ModJukeboxAutoStop.clear();
    }

    @SubscribeEvent
    public void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        for (int i = 1; i <= ModDiscs.LENGTHS.length; i++) {
            ResourceLocation id = new ResourceLocation(MODID, "disc" + i);
            event.getRegistry().register(new SoundEvent(id).setRegistryName(id));
        }
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> event) {
        for (int i = 1; i <= ModDiscs.LENGTHS.length; i++) {
            ResourceLocation id = new ResourceLocation(MODID, "disc" + i);
            ItemDisc disc = new ItemDisc("disc" + i, SoundEvent.REGISTRY.getObject(id), i <= 5 ? ModDiscs.LENGTHS[i - 1] : CustomSongs.length(i));
            if (!CustomSongs.isActive(i)) {
                disc.setCreativeTab(null);
            }
            DISCS.add(disc);
            event.getRegistry().register(disc);
        }
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void registerModels(ModelRegistryEvent event) {
        for (ItemDisc disc : DISCS) {
            ModelLoader.setCustomModelResourceLocation(disc, 0,
                    new ModelResourceLocation(disc.getRegistryName(), "inventory"));
        }
    }
}
