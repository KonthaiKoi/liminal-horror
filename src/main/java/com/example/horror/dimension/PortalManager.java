package com.example.horror.dimension;

import com.example.horror.block.WarpBlock;
import com.example.horror.config.ModConfig;
import com.example.horror.data.PlayerData;
import com.example.horror.entity.EntityKind;
import com.example.horror.event.Director;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** The exit graph. */
public final class PortalManager {
    private static final Random RANDOM = new Random();

    private PortalManager() {}

    public static List<Dim> ring(int ring) {
        return Arrays.stream(Dim.values()).filter(d -> d.ring == ring).toList();
    }

    public static Dim randomIn(int ring) {
        List<Dim> list = ring(ring);
        return list.get(RANDOM.nextInt(list.size()));
    }

    /** The fixed route walks through every layer of a ring, so hubs are always reachable. */
    public static Dim next(Dim dim) {
        List<Dim> list = ring(dim.ring);
        return list.get((list.indexOf(dim) + 1) % list.size());
    }

    private static void say(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("msg.horror." + key, args), true);
    }

    public static void use(ServerPlayer player, WarpBlock.Kind kind) {
        if (TravelManager.onCooldown(player)) return;
        Dim dim = Dim.of(player.level());
        if (dim == null) {
            if (ModConfig.DIMENSION_SLIPS.get()) TravelManager.travel(player, randomIn(1));
            return;
        }
        switch (kind) {
            case FIXED -> TravelManager.travel(player, next(dim));
            case RANDOM -> TravelManager.travel(player,
                    randomIn(dim.ring > 1 && RANDOM.nextInt(5) == 0 ? dim.ring - 1 : dim.ring));
            case SEALED -> {
                if (dim.ring == 4) {
                    TravelManager.travel(player, Dim.DELETION_CORE);
                } else if (PlayerData.of(player).getBoolean("seal" + dim.ring)) {
                    TravelManager.travel(player, ring(dim.ring + 1).get(0));
                } else {
                    say(player, "sealed", dim.ring);
                }
            }
            case HOME -> TravelManager.home(player);
            case ONCE -> {
                String flag = "once_" + dim.id;
                if (PlayerData.of(player).getBoolean(flag)) {
                    say(player, "used");
                } else {
                    PlayerData.of(player).putBoolean(flag, true);
                    TravelManager.travel(player, randomIn(1 + RANDOM.nextInt(dim.ring)));
                }
            }
            case BAIT -> {
                if (RANDOM.nextBoolean()) Director.spawn(player, EntityKind.BLOCK_ANOMALY);
                else TravelManager.travel(player, Dim.CORNERS);
            }
        }
    }
}
