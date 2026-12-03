package com.victoriamangles.mymusicmain;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModCreativeTab {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MyMusic.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MYMUSIC_TAB = CREATIVE_MODE_TABS.register(
            "mymusicmain_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mymusicmain"))
                    .icon(() -> new ItemStack(Items.MUSIC_DISC_13))
                    .displayItems((parameters, output) -> {
                        for (ModDiscs.DiscDefinition disc : ModDiscs.ALL) {
                            if (ModDiscs.isActiveSlot(disc.id())) {
                                output.accept(ModItems.ITEM_MAP.get(disc.id()).get());
                            }
                        }
                    })
                    .build()
    );
}
