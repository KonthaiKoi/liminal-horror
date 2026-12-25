package com.example.horror.lore;

import com.example.horror.block.CipherLockBlock;
import com.example.horror.data.PlayerData;
import com.example.horror.dimension.Dim;
import com.example.horror.dimension.Layouts;
import com.example.horror.dimension.PortalManager;
import com.example.horror.dimension.TravelManager;
import com.example.horror.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/** Clues, locks, fragments and the altered memory. */
public final class LoreManager {
    private LoreManager() {}

    private static void say(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable("msg.horror." + key, args));
    }

    /** Ring codes differ for every world seed. */
    public static int digit(ServerPlayer player, int ring, int index) {
        long seed = player.server.overworld().getSeed();
        return Layouts.hash((int) seed, (int) (seed >>> 32), ring * 10 + index) % 10;
    }

    public static void clue(ServerPlayer player) {
        Dim dim = Dim.of(player.level());
        if (dim == null || dim.ring > 3) return;
        int index = PortalManager.ring(dim.ring).indexOf(dim) % 4;
        PlayerData.of(player).putBoolean("clue" + dim.ring + "_" + index, true);
        say(player, "clue", dim.ring, index + 1, digit(player, dim.ring, index));
    }

    public static int clueCount(ServerPlayer player) {
        int count = 0;
        for (int r = 1; r <= 3; r++) {
            for (int i = 0; i < 4; i++) if (PlayerData.of(player).getBoolean("clue" + r + "_" + i)) count++;
        }
        return count;
    }

    public static void checkLock(ServerPlayer player, BlockPos first) {
        Dim dim = Dim.of(player.level());
        if (dim == null || dim.ring > 3) return;
        for (int i = 0; i < 4; i++) {
            BlockState state = player.level().getBlockState(first.east(i));
            if (!state.is(ModBlocks.CIPHER_LOCK.get())
                    || state.getValue(CipherLockBlock.DIGIT) != digit(player, dim.ring, i)) return;
        }
        CompoundTag data = PlayerData.of(player);
        if (!data.getBoolean("seal" + dim.ring)) {
            data.putBoolean("seal" + dim.ring, true);
            say(player, "lock_open");
        }
    }

    public static int seals(ServerPlayer player) {
        int count = 0;
        for (int r = 1; r <= 3; r++) if (PlayerData.of(player).getBoolean("seal" + r)) count++;
        return count;
    }

    public static int fragments(ServerPlayer player) {
        return Long.bitCount(PlayerData.of(player).getLong("fragments"));
    }

    public static void shard(ServerPlayer player) {
        Dim dim = Dim.of(player.level());
        if (dim == null) return;
        CompoundTag data = PlayerData.of(player);
        data.putLong("fragments", data.getLong("fragments") | (1L << dim.ordinal()));
        int count = fragments(player);
        say(player, "shard", count, Dim.values().length);
        say(player, "lore." + Math.min(5, (count - 1) / 3));
    }

    public static void memory(ServerPlayer player, boolean odd) {
        if (odd) {
            PlayerData.of(player).putBoolean("trueMemory", true);
            say(player, "true_memory");
        } else {
            CompoundTag data = PlayerData.of(player);
            data.putInt("corruption", data.getInt("corruption") + 2);
            say(player, "wrong_memory");
            TravelManager.travel(player, Dim.GLASS_CORRIDOR);
        }
    }
}
