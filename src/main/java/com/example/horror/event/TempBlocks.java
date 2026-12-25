package com.example.horror.event;

import com.example.horror.HorrorMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Every change the mod makes to a real world is recorded here and put back later. */
@Mod.EventBusSubscriber(modid = HorrorMod.MODID)
public class TempBlocks extends SavedData {
    private static final int FLAGS = 2 | 16;
    private ListTag entries = new ListTag();

    private static TempBlocks of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TempBlocks::load, TempBlocks::new, "horror_temp_blocks");
    }

    private static TempBlocks load(CompoundTag tag) {
        TempBlocks data = new TempBlocks();
        data.entries = tag.getList("e", Tag.TAG_COMPOUND);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("e", entries);
        return tag;
    }

    public static void place(ServerLevel level, BlockPos pos, BlockState state, int ticks) {
        TempBlocks data = of(level);
        if (data.entries.size() >= 2000 || level.getBlockEntity(pos) != null) return;
        CompoundTag e = new CompoundTag();
        e.putLong("p", pos.asLong());
        e.put("old", NbtUtils.writeBlockState(level.getBlockState(pos)));
        e.put("new", NbtUtils.writeBlockState(state));
        e.putLong("until", level.getGameTime() + ticks);
        data.entries.add(e);
        data.setDirty();
        level.setBlock(pos, state, FLAGS);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.getGameTime() % 100 != 0) return;
        TempBlocks data = of(level);
        for (int i = data.entries.size() - 1; i >= 0; i--) {
            CompoundTag e = data.entries.getCompound(i);
            BlockPos pos = BlockPos.of(e.getLong("p"));
            if (e.getLong("until") > level.getGameTime() || !level.isLoaded(pos)
                    || level.hasNearbyAlivePlayer(pos.getX(), pos.getY(), pos.getZ(), 6)) continue;
            BlockState placed = NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK), e.getCompound("new"));
            // leave the block alone if a player has changed it since
            if (level.getBlockState(pos) == placed) {
                level.setBlock(pos, NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK), e.getCompound("old")), FLAGS);
            }
            data.entries.remove(i);
            data.setDirty();
        }
    }
}
