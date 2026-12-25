/** Unprovoked neutral creatures go about their business. They never attack. */
package com.example.horror.entity.observer;

import com.example.horror.entity.AiState;
import com.example.horror.entity.EntityKind;
import com.example.horror.entity.HorrorEntity;
import net.minecraft.server.level.ServerPlayer;

public final class NeutralBrain {
    private NeutralBrain() {}

    public static void tick(HorrorEntity mob, ServerPlayer prey, double distance) {
        boolean watched = mob.watchedBy(prey);
        mob.setState(watched ? AiState.STALKING : AiState.OBSERVING);
        if (watched) {
            mob.halt();
        } else if (mob.kind() == EntityKind.SOMEONE && distance > 6) {
            mob.chase(prey, 0.6); // follows, stops when you turn around
        } else if (mob.tickCount % 80 == 0) {
            mob.getNavigation().moveTo(mob.getX() + mob.rng.nextInt(13) - 6, mob.getY(),
                    mob.getZ() + mob.rng.nextInt(13) - 6, 0.7);
        }
        if (mob.kind() == EntityKind.MOURNER && mob.tickCount % 90 == 0) {
            mob.voice("entity.ghast.ambient", 0.35F, 0.5F);
        }
        if (mob.kind() == EntityKind.SILHOUETTE && watched && mob.stateTicks() > 100) mob.vanish();
    }
}
