package com.victoriamangles.mymusicmain;

import net.minecraft.item.ItemRecord;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemDisc extends ItemRecord {

    public final int lengthSeconds;
    private final String id;

    public ItemDisc(String id, SoundEvent sound, int lengthSeconds) {
        super("mymusicmain." + id, sound);
        this.id = id;
        this.lengthSeconds = lengthSeconds;
        setRegistryName("mymusicmain", id);
        setUnlocalizedName("mymusicmain." + id);
        setCreativeTab(MyMusic.TAB);
    }

    private int number() {
        return Integer.parseInt(id.substring(4));
    }

    @Override
    @SuppressWarnings("deprecation")
    public String getItemStackDisplayName(net.minecraft.item.ItemStack stack) {
        return number() <= 5 ? super.getItemStackDisplayName(stack) : CustomSongs.name(number());
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("deprecation")
    public String getRecordNameLocal() {
        return number() <= 5 ? I18n.translateToLocal("record.mymusicmain." + id) : CustomSongs.name(number());
    }
}
