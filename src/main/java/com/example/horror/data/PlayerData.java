package com.example.horror.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Story progress per player UUID, kept in the overworld save. */
public class PlayerData extends SavedData {
    private static final String NAME = "horror_players";
    private final Map<UUID, CompoundTag> players = new HashMap<>();

    private static PlayerData store(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayerData::load, PlayerData::new, NAME);
    }

    /** The mutable record of a player. The store is marked dirty on every access. */
    public static CompoundTag of(ServerPlayer player) {
        PlayerData data = store(player.server);
        data.setDirty();
        return data.players.computeIfAbsent(player.getUUID(), k -> new CompoundTag());
    }

    public static void reset(ServerPlayer player) {
        PlayerData data = store(player.server);
        data.players.remove(player.getUUID());
        data.setDirty();
    }

    private static PlayerData load(CompoundTag tag) {
        PlayerData data = new PlayerData();
        for (String key : tag.getAllKeys()) {
            try {
                data.players.put(UUID.fromString(key), tag.getCompound(key));
            } catch (IllegalArgumentException ignored) {
                // unknown key
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        players.forEach((id, record) -> tag.put(id.toString(), record));
        return tag;
    }
}
