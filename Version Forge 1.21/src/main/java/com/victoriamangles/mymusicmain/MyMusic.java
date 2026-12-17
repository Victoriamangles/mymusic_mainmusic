package com.victoriamangles.mymusicmain;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;

@Mod(MyMusic.MODID)
public class MyMusic {

    public static final String MODID = "mymusicmain";

    public MyMusic(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        ModSounds.SOUNDS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTab.CREATIVE_MODE_TABS.register(modEventBus);

        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON, ModConfig.COMMON_SPEC, "MyMusic/MainMusic/mymusicmain-common.toml");
    }
}
