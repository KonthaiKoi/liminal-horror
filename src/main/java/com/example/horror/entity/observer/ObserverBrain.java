/** Observers only watch. Tricksters move when unwatched and interfere. */
package com.example.horror.entity.observer;

import com.example.horror.config.ModConfig;
import com.example.horror.entity.AiState;
import com.example.horror.entity.EntityKind;
import com.example.horror.entity.HorrorEntity;
import com.example.horror.event.MetaEvent;
import com.example.horror.net.Network;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

public final class ObserverBrain {
    private ObserverBrain() {}

    public static void tick(HorrorEntity mob, ServerPlayer prey, double distance) {
        boolean watched = mob.watchedBy(prey);
        if (mob.kind().brain == EntityKind.Brain.OBSERVER) {
            mob.setState(AiState.STALKING);
            if (mob.kind() == EntityKind.WANDERER && !watched && mob.tickCount % 40 == 0) {
                mob.getNavigation().moveTo(mob.getX() + mob.rng.nextInt(13) - 6, mob.getY(),
                        mob.getZ() + mob.rng.nextInt(13) - 6, 0.8);
            }
            if (distance < 8 || (watched && mob.stateTicks() > 80)) mob.vanish();
            return;
        }
        if (mob.state() == AiState.CHASE) {
            mob.chase(prey, 1.15);
            return;
        }
        mob.setState(AiState.STALKING);
        if (watched) {
            mob.halt();
        } else if (mob.specialWait == 0 && distance > 8) {
            mob.blink(prey, 4, 8);
            mob.specialWait = 100;
        } else {
            mob.chase(prey, 0.9);
        }
        if (mob.kind() == EntityKind.FLICKER && distance < 2.5) {
            if (ModConfig.META_HORROR.get()) {
                List<ItemStack> hotbar = prey.getInventory().items.subList(0, 9);
                Collections.shuffle(hotbar, mob.rng); // rearranged, never removed
                prey.inventoryMenu.broadcastChanges();
                Network.send(prey, MetaEvent.HOTBAR, mob.rng.nextLong());
            }
            mob.setState(AiState.CHASE);
        } else if (distance < 6 || mob.stateTicks() > 200) {
            mob.setState(AiState.CHASE);
        }
    }
}
