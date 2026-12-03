package com.victoriamangles.mymusicmain;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Erzwingt einen echten Stopp nach der eingestellten Disc-Laenge: Nach Ablauf
 * wird die Disc ueber JukeboxBlockEntity.popOutRecord() ausgeworfen - derselbe
 * Code-Pfad, den Vanilla beim manuellen Rechtsklick auf die Jukebox nutzt.
 *
 * Fix 26.11.2026:
 * - Wird eine Disc vorher manuell getauscht, wird der alte Timer verworfen
 *   (vorher flog die NEUE Disc zu frueh raus).
 * - Vor dem Auswerfen wird geprueft, dass noch genau dieselbe Disc drin liegt.
 * - Kein FakePlayer mehr noetig.
 * - Timer werden beim Beenden des Servers/der Welt geleert.
 *
 * Abschaltbar ueber die Config: playback.auto_stop_enabled
 */
@Mod.EventBusSubscriber(modid = MyMusic.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModJukeboxAutoStop {

    private record ScheduledStop(
            ResourceKey<Level> dimension,
            BlockPos pos,
            Item disc,
            long stopAtGameTime
    ) {}

    private static final List<ScheduledStop> SCHEDULED = new ArrayList<>();

    @SubscribeEvent
    public static void onRightClickJukebox(PlayerInteractEvent.RightClickBlock event) {
        if (!ModConfig.AUTO_STOP_ENABLED.get()) {
            return;
        }

        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof JukeboxBlock)) {
            return;
        }
        if (state.getValue(JukeboxBlock.HAS_RECORD)) {
            return; // schon belegt, kein Einlege-Vorgang
        }

        Item item = event.getItemStack().getItem();
        if (!(item instanceof RecordItem)) {
            return;
        }

        String discId = null;
        for (var entry : ModItems.ITEM_MAP.entrySet()) {
            if (entry.getValue().isPresent() && entry.getValue().get() == item) {
                discId = entry.getKey();
                break;
            }
        }
        if (discId == null) {
            return; // fremde Disc (z.B. Vanilla) - nicht anfassen
        }

        int lengthSeconds = 180;
        for (ModDiscs.DiscDefinition disc : ModDiscs.ALL) {
            if (disc.id().equals(discId)) {
                lengthSeconds = disc.lengthInSeconds();
                break;
            }
        }

        BlockPos fixedPos = pos.immutable();
        ResourceKey<Level> dimension = level.dimension();
        // Alten Timer dieser Jukebox verwerfen (Disc wurde vorher manuell getauscht)
        SCHEDULED.removeIf(s -> s.dimension().equals(dimension) && s.pos().equals(fixedPos));

        long stopAtTick = level.getGameTime() + ((long) lengthSeconds * 20L);
        SCHEDULED.add(new ScheduledStop(dimension, fixedPos, item, stopAtTick));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SCHEDULED.isEmpty()) {
            return;
        }

        List<ScheduledStop> due = new ArrayList<>();
        for (ScheduledStop stop : SCHEDULED) {
            ServerLevel level = event.getServer().getLevel(stop.dimension());
            if (level == null) {
                due.add(stop);
                continue;
            }
            if (level.getGameTime() >= stop.stopAtGameTime()) {
                forceStop(level, stop);
                due.add(stop);
            }
        }
        SCHEDULED.removeAll(due);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        SCHEDULED.clear();
    }

    private static void forceStop(ServerLevel level, ScheduledStop stop) {
        if (!level.isLoaded(stop.pos())) {
            return;
        }
        BlockState state = level.getBlockState(stop.pos());
        if (!(state.getBlock() instanceof JukeboxBlock) || !state.getValue(JukeboxBlock.HAS_RECORD)) {
            return; // wurde zwischenzeitlich schon manuell ausgeworfen
        }
        BlockEntity blockEntity = level.getBlockEntity(stop.pos());
        if (blockEntity instanceof JukeboxBlockEntity jukebox) {
            ItemStack current = jukebox.getRecord();
            if (!current.isEmpty() && current.getItem() == stop.disc()) {
                ItemStack record = current.copy();
                level.levelEvent(1010, stop.pos(), 0);
                jukebox.clearContent();
                level.setBlock(stop.pos(), state.setValue(JukeboxBlock.HAS_RECORD, false), 2);
                net.minecraft.world.level.block.Block.popResource(level, stop.pos().above(), record);
            }
        }
    }
}
