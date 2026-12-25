/** Hunters pursue, open doors, break soft blocks and leave decoys. */
package com.example.horror.entity.hunter;

import com.example.horror.config.ModConfig;
import com.example.horror.entity.AiState;
import com.example.horror.entity.HorrorEntity;
import com.example.horror.entity.Trait;
import com.example.horror.event.TempBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class HunterBrain {
    private HunterBrain() {}

    public static void tick(HorrorEntity mob, ServerPlayer prey, double distance) {
        if (mob.state() != AiState.CHASE) {
            mob.setState(AiState.STALKING);
            if (mob.watchedBy(prey)) mob.halt();
            else mob.chase(prey, 0.7);
            if (distance < 12 || mob.stateTicks() > 160) {
                mob.setState(AiState.CHASE);
                mob.voice("entity.warden.roar", 0.8F, 0.6F);
            }
            return;
        }
        mob.chase(prey, 1.1);
        abilities(mob, prey);
    }

    public static void abilities(HorrorEntity mob, ServerPlayer prey) {
        if (mob.tickCount % 10 != 0) return;
        ServerLevel level = (ServerLevel) mob.level();
        BlockPos ahead = mob.blockPosition().relative(mob.getDirection());
        if (mob.kind().has(Trait.DOOR_OPENER)) {
            for (BlockPos p : new BlockPos[]{mob.blockPosition(), ahead}) {
                BlockState state = level.getBlockState(p);
                if (state.is(BlockTags.WOODEN_DOORS) && state.getBlock() instanceof DoorBlock door && !door.isOpen(state)) {
                    door.setOpen(mob, level, state, p, true);
                }
            }
        }
        if (!ModConfig.BLOCK_GRIEFING.get()) return;
        if (mob.kind().has(Trait.BLOCK_BREAKER) && mob.horizontalCollision) {
            for (int up = 0; up <= 2; up++) {
                BlockPos p = ahead.above(up);
                BlockState state = level.getBlockState(p);
                // only leaves and glass; they grow back after a minute
                if (state.is(BlockTags.LEAVES) || state.is(Blocks.GLASS) || state.is(Blocks.GLASS_PANE)) {
                    TempBlocks.place(level, p, Blocks.AIR.defaultBlockState(), 1200);
                }
            }
        }
        if (mob.kind().has(Trait.BLOCK_PLACER) && mob.specialWait == 0 && mob.distanceTo(prey) > 6) {
            BlockPos p = prey.blockPosition().relative(prey.getDirection(), 2);
            if (level.getBlockState(p).isAir()) TempBlocks.place(level, p, Blocks.COBWEB.defaultBlockState(), 200);
            mob.specialWait = 120;
        }
    }
}
