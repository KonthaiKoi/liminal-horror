package com.example.horror.event;

import com.example.horror.config.ModConfig;
import com.example.horror.data.PlayerData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/** Multi-day arc, counted from the player's first day. */
public final class Pacing {
    private Pacing() {}

    public static int day(ServerPlayer player) {
        CompoundTag data = PlayerData.of(player);
        long today = player.server.overworld().getDayTime() / 24000L;
        if (!data.contains("firstDay")) data.putLong("firstDay", today);
        return (int) Math.max(1, today - data.getLong("firstDay") + 1);
    }

    public static int phase(ServerPlayer player) {
        int day = day(player);
        if (day >= ModConfig.PHASE_4_DAY.get()) return 4;
        if (day >= ModConfig.PHASE_3_DAY.get()) return 3;
        if (day >= ModConfig.PHASE_2_DAY.get()) return 2;
        return day >= ModConfig.PHASE_1_DAY.get() ? 1 : 0;
    }

    public static void setDay(ServerPlayer player, int day) {
        PlayerData.of(player).putLong("firstDay", player.server.overworld().getDayTime() / 24000L - (day - 1));
    }
}
