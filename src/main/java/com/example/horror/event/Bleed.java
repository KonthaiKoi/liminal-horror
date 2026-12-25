package com.example.horror.event;

import com.example.horror.block.WarpBlock;
import com.example.horror.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Misplaced structures: only in air above untouched natural ground, and removed again later. */
public final class Bleed {
    private record Part(int x, int y, int z, BlockState state) {}

    private Bleed() {}

    private static void add(List<Part> list, int x, int y, int z, Block block) {
        list.add(new Part(x, y, z, block.defaultBlockState()));
    }

    private static List<Part> design(int which) {
        List<Part> p = new ArrayList<>();
        switch (which) {
            case 0 -> { // a doorway with something behind it that is not there
                for (int y = 0; y < 3; y++) {
                    add(p, -1, y, 0, Blocks.DARK_OAK_LOG);
                    add(p, 1, y, 0, Blocks.DARK_OAK_LOG);
                }
                for (int x = -1; x <= 1; x++) add(p, x, 3, 0, Blocks.DARK_OAK_PLANKS);
                p.add(new Part(0, 0, 0, ModBlocks.WARP.get().defaultBlockState()
                        .setValue(WarpBlock.KIND, WarpBlock.Kind.RANDOM)));
            }
            case 1 -> { // streetlamp and bench
                for (int y = 0; y < 5; y++) add(p, 0, y, 0, Blocks.ANDESITE_WALL);
                add(p, 0, 5, 0, Blocks.SEA_LANTERN);
                add(p, 2, 0, 0, Blocks.SPRUCE_STAIRS);
                add(p, 3, 0, 0, Blocks.SPRUCE_STAIRS);
            }
            case 2 -> { // a grave
                add(p, 0, 0, 0, Blocks.STONE_BRICK_WALL);
                add(p, 0, 1, 0, Blocks.CHISELED_STONE_BRICKS);
                add(p, 0, 0, 2, Blocks.SOUL_LANTERN);
            }
            case 3 -> { // the corner of a room
                for (int i = 0; i < 4; i++) {
                    for (int y = 0; y < 3; y++) {
                        add(p, i, y, 0, Blocks.WHITE_TERRACOTTA);
                        if (i > 0) add(p, 0, y, i, Blocks.WHITE_TERRACOTTA);
                    }
                }
                add(p, 2, 0, 2, Blocks.BARREL);
                add(p, 2, 1, 2, Blocks.LANTERN);
            }
            default -> { // people who are not people
                for (int i = 0; i < 4; i++) {
                    add(p, i * 2, 0, 0, Blocks.ANDESITE_WALL);
                    add(p, i * 2, 1, 0, Blocks.WHITE_CONCRETE);
                }
            }
        }
        return p;
    }

    public static boolean appear(ServerPlayer player, Random random) {
        ServerLevel level = player.serverLevel();
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = 28 + random.nextInt(24);
        int x = (int) (player.getX() + Math.cos(angle) * distance);
        int z = (int) (player.getZ() + Math.sin(angle) * distance);
        if (!level.isLoaded(new BlockPos(x, player.getBlockY(), z))) return false;
        BlockPos base = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);

        // never near anything a player might have built
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-8, -3, -8), base.offset(8, 6, 8))) {
            BlockState state = level.getBlockState(p);
            if (state.hasBlockEntity() || state.is(BlockTags.PLANKS) || state.is(BlockTags.DOORS)
                    || state.is(BlockTags.BEDS) || state.is(Blocks.FARMLAND)) return false;
        }
        List<Part> parts = design(random.nextInt(5));
        for (Part part : parts) {
            BlockPos pos = base.offset(part.x(), part.y(), part.z());
            BlockState now = level.getBlockState(pos);
            if (!now.canBeReplaced() || !now.getFluidState().isEmpty()) return false;
            if (part.y() == 0 && !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                return false;
            }
        }
        for (Part part : parts) {
            TempBlocks.place(level, base.offset(part.x(), part.y(), part.z()), part.state(), 12000);
        }
        return true;
    }
}
