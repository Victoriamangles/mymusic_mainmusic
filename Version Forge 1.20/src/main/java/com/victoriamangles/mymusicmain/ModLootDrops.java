package com.victoriamangles.mymusicmain;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Mod.EventBusSubscriber(modid = MyMusic.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModLootDrops {

    private static final Random RANDOM = new Random();

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!ModConfig.LOOT_CHEST_ENABLED.get()) {
            return;
        }

        String tableId = event.getName().toString();
        List<? extends String> configuredTables = ModConfig.LOOT_CHEST_TABLES.get();

        if (!configuredTables.contains(tableId)) {
            return;
        }

        List<Item> activeDiscs = getActiveDiscItems();
        if (activeDiscs.isEmpty()) {
            return;
        }

        LootPool.Builder poolBuilder = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance((float) (double) ModConfig.LOOT_CHEST_CHANCE.get()));

        for (Item disc : activeDiscs) {
            poolBuilder.add(LootItem.lootTableItem(disc).setWeight(1));
        }

        java.util.List<LootPool> pools = net.minecraftforge.fml.util.ObfuscationReflectionHelper
                .getPrivateValue(net.minecraft.world.level.storage.loot.LootTable.class, event.getTable(), "f_79109_");
        pools.add(poolBuilder.build());
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!ModConfig.MOB_DROP_ENABLED.get()) {
            return;
        }

        Entity entity = event.getEntity();
        if (!(entity instanceof Monster)) {
            return;
        }
        if (entity instanceof PartEntity<?>) {
            return;
        }

        double chance = ModConfig.MOB_DROP_CHANCE.get();
        if (RANDOM.nextDouble() >= chance) {
            return;
        }

        List<Item> activeDiscs = getActiveDiscItems();
        if (activeDiscs.isEmpty()) {
            return;
        }

        Item randomDisc = activeDiscs.get(RANDOM.nextInt(activeDiscs.size()));
        entity.spawnAtLocation(new ItemStack(randomDisc));
    }

    /**
     * Nur AKTIVE Discs (Disc1-5 + die per Config freigeschalteten) werden
     * in Kisten/Drops gestreut - inaktive Platzhalter-Slots bleiben aussen vor.
     */
    private static List<Item> getActiveDiscItems() {
        List<Item> items = new ArrayList<>();
        for (ModDiscs.DiscDefinition disc : ModDiscs.ALL) {
            if (!ModDiscs.isActiveSlot(disc.id())) {
                continue;
            }
            var registryObject = ModItems.ITEM_MAP.get(disc.id());
            if (registryObject != null && registryObject.isPresent()) {
                items.add(registryObject.get());
            }
        }
        return items;
    }
}
