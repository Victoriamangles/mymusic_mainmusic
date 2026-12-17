package com.victoriamangles.mymusicmain;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;

@Mod(MyMusic.MODID)
public class MyMusic {

    public static final String MODID = "mymusicmain";

    public MyMusic(IEventBus modEventBus) {
        ModSounds.SOUNDS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTab.CREATIVE_MODE_TABS.register(modEventBus);

        ModLoadingContext.get().registerConfig(Type.COMMON, ModConfig.COMMON_SPEC, "MyMusic/MainMusic/mymusicmain-common.toml");
    }
}
