package com.victoriamangles.mymusicmain;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ModCreativeTab {

    public static final CreativeModeTab MYMUSIC_TAB = new CreativeModeTab(MyMusic.MODID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Items.MUSIC_DISC_13);
        }
    };
}
