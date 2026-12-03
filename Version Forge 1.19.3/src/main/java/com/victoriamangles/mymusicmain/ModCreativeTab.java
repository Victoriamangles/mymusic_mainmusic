package com.victoriamangles.mymusicmain;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.CreativeModeTabEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MyMusic.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModCreativeTab {

    @SubscribeEvent
    public static void register(CreativeModeTabEvent.Register event) {
        event.registerCreativeModeTab(new ResourceLocation(MyMusic.MODID, "mymusicmain_tab"), builder -> builder
                .title(Component.translatable("itemGroup.mymusicmain"))
                .icon(() -> new ItemStack(Items.MUSIC_DISC_13))
                .displayItems((features, output, operator) -> {
                    for (ModDiscs.DiscDefinition disc : ModDiscs.ALL) {
                        output.accept(ModItems.ITEM_MAP.get(disc.id()).get());
                    }
                }));
    }
}
