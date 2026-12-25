package com.example.horror.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/** Safe standing places in loaded chunks. */
public final class Spots {
    private Spots() {}

    public static boolean standable(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) return false;
        BlockState floor = level.getBlockState(pos.below());
        if (floor.getCollisionShape(level, pos.below()).isEmpty()) return false;
        return clear(level, pos) && clear(level, pos.above());
    }

    private static boolean clear(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty();
    }

    public static BlockPos ground(Level level, double x, double y, double z) {
        BlockPos start = BlockPos.containing(x, y, z);
        for (int dy = 0; dy <= 6; dy++) {
            if (standable(level, start.above(dy))) return start.above(dy);
            if (standable(level, start.below(dy))) return start.below(dy);
        }
        return null;
    }

    public static BlockPos find(Level level, Player player, Random random, int min, int max, boolean away) {
        Vec3 look = player.getViewVector(1F).multiply(1, 0, 1).normalize();
        for (int i = 0; i < 48; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = min + random.nextDouble() * Math.max(1, max - min);
            Vec3 dir = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            if (i < 32 && away && dir.dot(look) > 0.6) continue;
            BlockPos pos = ground(level, player.getX() + dir.x * distance, player.getY(), player.getZ() + dir.z * distance);
            if (pos != null) return pos;
        }
        return null;
    }
}
