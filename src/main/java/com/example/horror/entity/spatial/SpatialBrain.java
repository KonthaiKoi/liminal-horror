/** Creatures that bend space, and the climax confrontation. */
package com.example.horror.entity.spatial;

import com.example.horror.config.ModConfig;
import com.example.horror.dimension.Dim;
import com.example.horror.dimension.PortalManager;
import com.example.horror.dimension.TravelManager;
import com.example.horror.entity.AiState;
import com.example.horror.entity.EntityKind;
import com.example.horror.entity.HorrorEntity;
import com.example.horror.entity.hunter.HunterBrain;
import com.example.horror.event.Director;
import com.example.horror.event.MetaEvent;
import com.example.horror.net.Network;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class SpatialBrain {
    private SpatialBrain() {}

    public static void tick(HorrorEntity mob, ServerPlayer prey, double distance) {
        if (mob.kind() == EntityKind.ACCUSER) {
            accuser(mob, prey, distance);
            return;
        }
        mob.setState(AiState.CHASE);
        if (mob.kind() == EntityKind.COMPLIANCE_ANGEL && mob.watchedBy(prey)) {
            mob.halt();
            return;
        }
        mob.chase(prey, 1.0);
        if (mob.kind() == EntityKind.SPHERE && distance < 2.2 && ModConfig.DIMENSION_SLIPS.get()
                && !TravelManager.onCooldown(prey)) {
            Dim here = Dim.of(mob.level());
            mob.discard();
            TravelManager.travel(prey, PortalManager.randomIn(here == null ? 1 : here.ring));
        }
        if (mob.kind() == EntityKind.DEMONIC_FISH && prey.isInWater() && distance < 8 && mob.tickCount % 20 == 0) {
            prey.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
        }
    }

    private static void accuser(HorrorEntity mob, ServerPlayer prey, double distance) {
        mob.setState(AiState.CHASE);
        float health = mob.getHealth() / mob.getMaxHealth();
        mob.chase(prey, health < 0.33F ? 1.35 : 1.0);
        HunterBrain.abilities(mob, prey);
        if (mob.tickCount % 200 != 0) return;
        mob.voice("entity.warden.roar", 1.4F, 0.5F);
        prey.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, false, false));
        Network.send(prey, MetaEvent.SHAKE, mob.rng.nextLong());
        if (distance > 10) mob.blink(prey, 4, 8);
        if (health < 0.66F) Director.spawn(prey, EntityKind.SILHOUETTE);
        if (health < 0.33F) Director.spawn(prey, EntityKind.FLICKER);
    }
}
