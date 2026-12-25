package com.example.horror.dimension;

import com.example.horror.data.PlayerData;
import com.example.horror.net.Network;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

/** All movement between layers goes through here. */
public final class TravelManager {
    private TravelManager() {}

    public static boolean onCooldown(ServerPlayer player) {
        long until = PlayerData.of(player).getLong("travelUntil");
        long now = player.server.overworld().getGameTime();
        return until > now && until - now <= 100;
    }

    public static void saveAnchor(ServerPlayer player) {
        CompoundTag a = new CompoundTag();
        a.putDouble("x", player.getX());
        a.putDouble("y", player.getY());
        a.putDouble("z", player.getZ());
        PlayerData.of(player).put("anchor", a);
    }

    private static void prepare(ServerPlayer player) {
        player.stopRiding();
        player.ejectPassengers();
        player.fallDistance = 0F;
        Network.cleanup(player);
        PlayerData.of(player).putLong("travelUntil", player.server.overworld().getGameTime() + 100);
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
    }

    public static boolean travel(ServerPlayer player, Dim dim) {
        ServerLevel target = player.server.getLevel(dim.key());
        if (target == null) return false;
        if (player.level().dimension() == Level.OVERWORLD) saveAnchor(player);
        prepare(player);
        player.teleportTo(target, 4.5, Layouts.FLOOR + 1, 4.5, player.getYRot(), 0F);
        return true;
    }

    public static void home(ServerPlayer player) {
        ServerLevel overworld = player.server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        double x = spawn.getX() + 0.5, y = spawn.getY(), z = spawn.getZ() + 0.5;
        CompoundTag data = PlayerData.of(player);
        if (data.contains("anchor")) {
            CompoundTag a = data.getCompound("anchor");
            x = a.getDouble("x");
            y = a.getDouble("y");
            z = a.getDouble("z");
        }
        prepare(player);
        player.teleportTo(overworld, x, y, z, player.getYRot(), 0F);
    }
}
