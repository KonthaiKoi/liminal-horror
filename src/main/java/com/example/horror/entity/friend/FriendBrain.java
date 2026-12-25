/** The few that mean no harm: they help, or only follow for a while, then leave. */
package com.example.horror.entity.friend;

import com.example.horror.entity.AiState;
import com.example.horror.entity.EntityKind;
import com.example.horror.entity.HorrorEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

public final class FriendBrain {
    private FriendBrain() {}

    public static void tick(HorrorEntity mob, ServerPlayer player, double distance) {
        mob.setState(AiState.OBSERVING);
        if (mob.kind() != EntityKind.CARETAKER) {
            if (distance > 4) mob.chase(player, 1.0);
            else mob.halt();
        }
        if (mob.kind() == EntityKind.LANTERN_CHILD && mob.tickCount % 20 == 0 && distance < 16) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false));
            // a trail of light towards the fixed way out of this layer
            Vec3 way = new Vec3(48.5 - player.getX(), 0, 2.5 - player.getZ()).normalize();
            for (int i = 2; i <= 6; i++) {
                player.serverLevel().sendParticles(player, ParticleTypes.END_ROD, false,
                        player.getX() + way.x * i, player.getY() + 0.3, player.getZ() + way.z * i, 1, 0, 0, 0, 0);
            }
        }
        if (mob.kind() == EntityKind.PALE_CAT && mob.tickCount % 40 == 0) {
            var threats = mob.level().getEntitiesOfClass(HorrorEntity.class, mob.getBoundingBox().inflate(16),
                    e -> e.kind().side == EntityKind.Side.HOSTILE);
            if (!threats.isEmpty()) {
                mob.voice("entity.cat.hiss", 1F, 0.8F);
                threats.forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false)));
            }
        }
    }
}
