package com.victoriamangles.mymusicmain;

import net.minecraft.block.BlockJukebox;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ModJukeboxAutoStop {

    private static final class Stop {
        final int dimension;
        final BlockPos pos;
        final Item disc;
        final long at;

        Stop(int dimension, BlockPos pos, Item disc, long at) {
            this.dimension = dimension;
            this.pos = pos;
            this.disc = disc;
            this.at = at;
        }
    }

    private static final List<Stop> SCHEDULED = new ArrayList<>();

    public static void clear() {
        SCHEDULED.clear();
    }

    @SubscribeEvent
    public void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        if (!ModConfig.autoStop || world.isRemote) {
            return;
        }
        IBlockState state = world.getBlockState(event.getPos());
        Item item = event.getItemStack().getItem();
        if (!(state.getBlock() instanceof BlockJukebox) || state.getValue(BlockJukebox.HAS_RECORD)
                || !(item instanceof ItemDisc)) {
            return;
        }
        int dimension = world.provider.getDimension();
        BlockPos pos = event.getPos().toImmutable();
        SCHEDULED.removeIf(s -> s.dimension == dimension && s.pos.equals(pos));
        SCHEDULED.add(new Stop(dimension, pos, item, world.getTotalWorldTime() + ((ItemDisc) item).lengthSeconds * 20L));
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SCHEDULED.isEmpty() || !(event.world instanceof WorldServer)) {
            return;
        }
        int dimension = event.world.provider.getDimension();
        for (Iterator<Stop> it = SCHEDULED.iterator(); it.hasNext(); ) {
            Stop stop = it.next();
            if (stop.dimension == dimension && event.world.getTotalWorldTime() >= stop.at) {
                forceStop(event.world, stop);
                it.remove();
            }
        }
    }

    private static void forceStop(World world, Stop stop) {
        if (!world.isBlockLoaded(stop.pos)) {
            return;
        }
        IBlockState state = world.getBlockState(stop.pos);
        TileEntity tile = world.getTileEntity(stop.pos);
        if (!(state.getBlock() instanceof BlockJukebox) || !state.getValue(BlockJukebox.HAS_RECORD)
                || !(tile instanceof BlockJukebox.TileEntityJukebox)) {
            return;
        }
        BlockJukebox.TileEntityJukebox jukebox = (BlockJukebox.TileEntityJukebox) tile;
        ItemStack current = jukebox.getRecord();
        if (current.isEmpty() || current.getItem() != stop.disc) {
            return;
        }
        ItemStack record = current.copy();
        world.playEvent(1010, stop.pos, 0);
        world.playRecord(stop.pos, null);
        jukebox.setRecord(ItemStack.EMPTY);
        world.setBlockState(stop.pos, state.withProperty(BlockJukebox.HAS_RECORD, false), 2);
        world.spawnEntity(new EntityItem(world, stop.pos.getX() + 0.5, stop.pos.getY() + 1.0,
                stop.pos.getZ() + 0.5, record));
    }
}
