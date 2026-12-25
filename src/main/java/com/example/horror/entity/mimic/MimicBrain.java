/** Block-warp anomaly: a block until you come close. Follower: unseen until it is close. */
package com.example.horror.entity.mimic;

import com.example.horror.config.ModConfig;
import com.example.horror.dimension.PortalManager;
import com.example.horror.dimension.TravelManager;
import com.example.horror.entity.AiState;
import com.example.horror.entity.EntityKind;
import com.example.horror.entity.HorrorEntity;
import net.minecraft.server.level.ServerPlayer;

public final class MimicBrain {
    private MimicBrain() {}

    public static void tick(HorrorEntity mob, ServerPlayer prey, double distance) {
        if (mob.kind() == EntityKind.FOLLOWER) {
            if (mob.state() == AiState.CHASE) {
                mob.chase(prey, 1.0);
                return;
            }
            mob.setState(AiState.STALKING);
            mob.chase(prey, 0.75);
            if (mob.tickCount % 24 == 0) mob.voice("block.stone.step", 0.8F, 0.6F);
            if (distance < 4) mob.setState(AiState.CHASE);
            return;
        }
        if (mob.state() != AiState.CHASE) {
            mob.halt();
            if (distance < 4) {
                mob.setState(AiState.CHASE);
                mob.voice("entity.enderman.scream", 1F, 0.5F);
            }
            return;
        }
        mob.chase(prey, 1.2);
        // touching it moves you somewhere else
        if (distance < 1.6 && ModConfig.DIMENSION_SLIPS.get() && !TravelManager.onCooldown(prey)) {
            mob.discard();
            TravelManager.travel(prey, PortalManager.randomIn(1 + mob.rng.nextInt(3)));
        }
    }
}
