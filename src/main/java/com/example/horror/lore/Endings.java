package com.example.horror.lore;

import com.example.horror.data.PlayerData;
import com.example.horror.dimension.Dim;
import com.example.horror.dimension.TravelManager;
import com.example.horror.entity.EntityKind;
import com.example.horror.event.Director;
import com.example.horror.event.MetaEvent;
import com.example.horror.net.Network;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerPlayer;

/** Four endings, decided by what the player actually did. */
public final class Endings {
    public static final int FRAGMENTS_NEEDED = 16;
    public static final int CORRUPTION_LIMIT = 12;

    private Endings() {}

    private static void say(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable("msg.horror." + key, args));
    }

    public static void gate(ServerPlayer player) {
        CompoundTag data = PlayerData.of(player);
        if (data.getInt("corruption") >= CORRUPTION_LIMIT) {
            finish(player, "corrupted");
            return;
        }
        boolean ready = LoreManager.fragments(player) >= FRAGMENTS_NEEDED && LoreManager.seals(player) == 3
                && data.getBoolean("trueMemory");
        if (ready && data.getBoolean("bossDefeated")) {
            finish(player, "true");
        } else if (ready) {
            if (Director.spawn(player, EntityKind.ACCUSER)) say(player, "boss");
        } else if (player.isShiftKeyDown()) {
            finish(player, "escape");
        } else {
            say(player, "need", LoreManager.fragments(player), FRAGMENTS_NEEDED, LoreManager.seals(player),
                    String.valueOf(data.getBoolean("trueMemory")));
            say(player, "sneak");
        }
    }

    /** Endings only change story state and position. No world or file is ever deleted. */
    public static void finish(ServerPlayer player, String ending) {
        PlayerData.of(player).putString("ending", ending);
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("msg.horror.ending." + ending)));
        say(player, "ending." + ending);
        switch (ending) {
            case "true", "escape" -> TravelManager.home(player);
            case "corrupted" -> {
                TravelManager.travel(player, Dim.BROADCAST_STATIC);
                Network.send(player, MetaEvent.STATIC, 1L);
            }
            default -> {
                TravelManager.travel(player, Dim.DELETION_CORE);
                Network.send(player, MetaEvent.FAKE_DEATH, 1L);
            }
        }
    }
}
