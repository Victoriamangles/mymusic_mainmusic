package com.victoriamangles.mymusicmain;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(MyMusic.MODID)
public class MyMusic {

    public static final String MODID = "mymusicmain";

    public MyMusic(IEventBus modEventBus, ModContainer container) {
        ModSounds.SOUNDS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTab.CREATIVE_MODE_TABS.register(modEventBus);

        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, ModConfig.COMMON_SPEC, "MyMusic/MainMusic/mymusicmain-common.toml");
    }
}
