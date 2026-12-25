package com.example.horror.dimension;

import com.example.horror.block.CipherLockBlock;
import com.example.horror.block.MemoryPaneBlock;
import com.example.horror.block.WarpBlock;
import com.example.horror.registry.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 32x32 cells. The walkways x=3..5 and z=3..5 of every cell are always open with a solid floor,
 * so every exit, clue and lock can be reached on foot.
 */
public final class Layouts {
    public static final int FLOOR = 63;

    private Layouts() {}

    public static int hash(int x, int z, int salt) {
        int h = x * 374761393 + z * 668265263 + salt * 1274126177;
        h = (h ^ (h >>> 13)) * 1103515245;
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }

    private static BlockState s(Block block) {
        return block.defaultBlockState();
    }

    private static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }

    public static BlockState block(Dim dim, int x, int y, int z) {
        if (y == 0) return s(Blocks.BEDROCK);
        int cx = Math.floorDiv(x, 32), cz = Math.floorDiv(z, 32);
        int lx = Math.floorMod(x, 32), lz = Math.floorMod(z, 32);
        int h = y - FLOOR;
        if (h >= 1 && h <= 2) {
            BlockState station = station(dim, cx, cz, lx, lz, h);
            if (station != null) return station;
        }
        BlockState state = style(dim.style, lx, lz, h, cx, cz);
        boolean walkway = (lx >= 3 && lx <= 5) || (lz >= 3 && lz <= 5);
        // keep the floor under walkways and stations, and head room above them
        boolean stationSide = lz == 2 || lx == 2;
        if (walkway || stationSide) {
            if (h == 0) return state.isAir() || !state.getFluidState().isEmpty() ? s(Blocks.POLISHED_DEEPSLATE) : state;
            if (walkway && h >= 1 && h <= 3) return air();
        }
        return state;
    }

    private static BlockState warp(WarpBlock.Kind kind) {
        return ModBlocks.WARP.get().defaultBlockState().setValue(WarpBlock.KIND, kind);
    }

    /** Guaranteed points of interest, placed beside the walkways. */
    private static BlockState station(Dim dim, int cx, int cz, int lx, int lz, int h) {
        boolean north = lz == 2 && lx == 16, west = lx == 2 && lz == 16;
        if (dim == Dim.GLASS_CORRIDOR && lz == 2 && lx >= 10 && lx <= 22 && (lx - 10) % 3 == 0) {
            boolean odd = (lx - 10) / 3 == hash(cx, cz, 41) % 5;
            return ModBlocks.MEMORY_PANE.get().defaultBlockState().setValue(MemoryPaneBlock.ODD, odd);
        }
        if (h != 1) return null;
        if (north && cx == 1 && cz == 0) return warp(WarpBlock.Kind.FIXED);
        if (north && cx == -1 && cz == 0) return warp(WarpBlock.Kind.RANDOM);
        if (west && cx == 0 && cz == 1) return warp(WarpBlock.Kind.SEALED);
        if (west && cx == 0 && cz == -1 && dim.home) return warp(WarpBlock.Kind.HOME);
        if (north && cx == 2 && cz == 2) return warp(WarpBlock.Kind.ONCE);
        if (lx == 2 && lz == 22 && (cx != 0 || cz != 0) && hash(cx, cz, 5) % 5 == 0) return warp(WarpBlock.Kind.BAIT);
        if (north && cx == 1 && cz == 1 && dim.ring < 4) return s(ModBlocks.CLUE_STONE.get());
        if (north && cx == -1 && cz == -1) return s(ModBlocks.MEMORY_SHARD.get());
        boolean hub = dim == Dim.WAITING_ROOM || dim == Dim.ENDLESS_LIBRARY || dim == Dim.BROADCAST_STATIC;
        if (hub && cx == 0 && cz == 0 && lz == 2 && lx >= 10 && lx <= 13) {
            return ModBlocks.CIPHER_LOCK.get().defaultBlockState().setValue(CipherLockBlock.INDEX, lx - 10);
        }
        if (dim == Dim.DELETION_CORE && cx == 0 && cz == 0 && lz == 2 && lx == 20) return s(ModBlocks.ENDING_GATE.get());
        return null;
    }

    private static BlockState room(int lx, int lz, int h, int size, int height, int cx, int cz,
                                   Block floor, Block wall, Block roof, Block lamp, int lampChance) {
        if (h == 0) return s(floor);
        if (h < 0 || h > height) return air();
        int rx = lx % size, rz = lz % size;
        if (h == height) {
            boolean lit = rx == size / 2 && rz == size / 2 && hash(cx * 32 + lx, cz * 32 + lz, 2) % 10 < lampChance;
            return s(lit ? lamp : roof);
        }
        boolean wallX = rx == 0, wallZ = rz == 0;
        if (!wallX && !wallZ) return air();
        int along = wallX ? rz : rx;
        boolean door = h <= 3 && along >= size / 2 - 1 && along <= size / 2 + 1
                && hash(cx * 32 + lx - rx, cz * 32 + lz - rz, wallX ? 3 : 4) % 4 != 0;
        return door && !(wallX && wallZ) ? air() : s(wall);
    }

    private static BlockState style(Dim.Style style, int lx, int lz, int h, int cx, int cz) {
        int wx = cx * 32 + lx, wz = cz * 32 + lz;
        int pick = hash(cx, cz, 11) % 4;
        boolean plot = lx >= 9 && lx <= 25 && lz >= 9 && lz <= 25;
        boolean rim = plot && (lx == 9 || lx == 25 || lz == 9 || lz == 25);
        boolean doorway = lz == 9 && lx >= 16 && lx <= 18 && h <= 3;
        switch (style) {
            case ROAD -> {
                boolean road = lx >= 12 && lx <= 20 || lz >= 12 && lz <= 20;
                if (h == 0) return s(road ? (lx == 16 && lz % 4 < 2 ? Blocks.YELLOW_CONCRETE : Blocks.BLACK_CONCRETE) : Blocks.GRAY_CONCRETE);
                if (lx == 10 && lz == 10 && h >= 1 && h <= 6) return s(h == 6 ? Blocks.SEA_LANTERN : Blocks.ANDESITE_WALL);
                // the wreck in the middle of the junction
                if (pick == 0 && lx >= 14 && lx <= 18 && lz >= 15 && lz <= 17) {
                    if (h == 1) return s(Blocks.RED_CONCRETE);
                    if (h == 2 && lx >= 15 && lx <= 17) return s(Blocks.TINTED_GLASS);
                }
                return air();
            }
            case ROOMS -> { return room(lx, lz, h, 16, 5, cx, cz, Blocks.SMOOTH_STONE, Blocks.WHITE_TERRACOTTA, Blocks.SMOOTH_STONE, Blocks.SEA_LANTERN, 7); }
            case WARD -> {
                if (h == 1 && lx % 8 == 6 && lz % 8 >= 2 && lz % 8 <= 3) return s(Blocks.WHITE_WOOL);
                return room(lx, lz, h, 8, 5, cx, cz, Blocks.LIGHT_GRAY_CONCRETE, Blocks.CYAN_TERRACOTTA, Blocks.STONE_BRICKS, Blocks.SEA_LANTERN, 4);
            }
            case SUBURB, MONO -> {
                boolean mono = style == Dim.Style.MONO;
                if (h == 0) return s(mono ? Blocks.WHITE_CONCRETE : (plot ? Blocks.PODZOL : Blocks.COARSE_DIRT));
                if (rim && h >= 1 && h <= 4) {
                    if (doorway) return air();
                    if (h == 2 && (lx + lz) % 5 == 0) return s(Blocks.GLASS);
                    return s(mono ? Blocks.BLACK_CONCRETE : (pick % 2 == 0 ? Blocks.SPRUCE_PLANKS : Blocks.BIRCH_PLANKS));
                }
                if (plot && h == 5) return s(mono ? Blocks.BLACK_CONCRETE : Blocks.DARK_OAK_PLANKS);
                if (plot && h == 4 && lx == 17 && lz == 17) return s(Blocks.SHROOMLIGHT);
                return air();
            }
            case PLATFORM -> {
                if (h == 0) return s(lz >= 14 && lz <= 18 ? Blocks.GRAVEL : Blocks.STONE_BRICKS);
                if (h == 1 && (lz == 15 || lz == 17) && (lx < 2 || lx > 6)) return s(Blocks.RAIL);
                if (lx % 10 == 0 && lz == 11 && h >= 1 && h <= 5) return s(Blocks.DEEPSLATE_BRICKS);
                if (h == 6 && lz >= 8 && lz <= 22) return s(lx % 10 == 5 && lz == 11 ? Blocks.SEA_LANTERN : Blocks.DEEPSLATE_TILES);
                return air();
            }
            case GARDEN -> {
                if (h == 0) return s(hash(wx, wz, 1) % 9 == 0 ? Blocks.MAGENTA_GLAZED_TERRACOTTA : Blocks.MOSS_BLOCK);
                // oversized mushrooms
                int dx = lx - 17, dz = lz - 17;
                if (dx == 0 && dz == 0 && h >= 1 && h <= 7 + pick) return s(Blocks.MUSHROOM_STEM);
                if (h == 8 + pick && dx * dx + dz * dz <= 30) return s(pick % 2 == 0 ? Blocks.RED_MUSHROOM_BLOCK : Blocks.PURPLE_WOOL);
                if (h == 7 + pick && dx * dx + dz * dz == 16) return s(Blocks.SHROOMLIGHT);
                return air();
            }
            case SNOW -> {
                if (h == 0) return s(Blocks.SNOW_BLOCK);
                int dx = Math.abs(lx - 14), dz = Math.abs(lz - 18);
                if (dx == 0 && dz == 0 && h >= 1 && h <= 8) return s(Blocks.SPRUCE_LOG);
                if (h >= 3 && h <= 9 && dx + dz <= (10 - h) / 2) return s(Blocks.PACKED_ICE);
                if (lx == 24 && lz == 10 && h == 1) return s(Blocks.JACK_O_LANTERN);
                return air();
            }
            case ISLANDS -> {
                int dx = lx - 17, dz = lz - 17;
                if (h == 0 && dx * dx + dz * dz <= 60) return s(Blocks.PINK_WOOL);
                if (h == 7 && dx * dx + dz * dz <= 16) return s(Blocks.WHITE_WOOL);
                if (h == 1 && dx == 0 && dz == 0) return s(Blocks.LANTERN);
                return air();
            }
            case HOUSE -> {
                if (h >= 6 && h <= 11) return room(lx, lz, h - 6, 8, 5, cx + 7, cz, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.OAK_PLANKS, Blocks.SHROOMLIGHT, 2);
                if (lx == 12 && lz >= 10 && lz <= 15) return h >= 1 && h <= lz - 9 ? s(Blocks.OAK_PLANKS) : (h == 0 ? s(Blocks.DARK_OAK_PLANKS) : air());
                if (lx == 12 && lz >= 8 && lz <= 16 && h == 5) return air();
                return room(lx, lz, h, 8, 5, cx, cz, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS, Blocks.SHROOMLIGHT, 3);
            }
            case LIBRARY -> {
                if (h == 0) return s(Blocks.DARK_OAK_PLANKS);
                if (lz % 5 == 0 && lx % 16 > 7 && h >= 1 && h <= 6) return s(Blocks.BOOKSHELF);
                if (h == 8) return s(lx % 8 == 4 && lz % 8 == 2 ? Blocks.SHROOMLIGHT : Blocks.SPRUCE_PLANKS);
                return air();
            }
            case LAPIS -> {
                if (h == -1) return s(Blocks.LAPIS_BLOCK);
                if (h == 0) return s(Blocks.WATER);
                return lx % 8 == 0 && lz % 8 > 2 || lz % 8 == 0 && lx % 8 > 2
                        ? (h >= 1 && h <= 4 ? s(lx % 8 == 4 && h == 2 ? Blocks.SEA_LANTERN : Blocks.LAPIS_BLOCK) : air()) : air();
            }
            case BEDROCK -> {
                if (h == 1 && lx % 8 == 1 && lz % 8 == 1) return s(Blocks.REDSTONE_TORCH);
                return room(lx, lz, h, 8, 4, cx, cz, Blocks.BEDROCK, Blocks.BEDROCK, Blocks.BEDROCK, Blocks.GLOWSTONE, 1);
            }
            case MAZE -> {
                if (h == 0) return s(Blocks.NETHER_BRICKS);
                if (h < 1 || h > 4) return air();
                if (lx % 4 == 0 && lz % 4 == 0) return s(Blocks.RED_NETHER_BRICKS);
                boolean along = hash(wx / 4, wz / 4, 8) % 2 == 0;
                return (along ? lx % 4 == 0 : lz % 4 == 0) ? s(Blocks.NETHER_BRICKS) : air();
            }
            case RUINS -> {
                if (h == 0) return s(hash(wx, wz, 3) % 5 == 0 ? Blocks.GRAVEL : Blocks.COBBLESTONE);
                if (rim && h >= 1 && h <= hash(wx, wz, 4) % 6) return s(hash(wx, wz, 6) % 3 == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS);
                if (pick == 1 && lx == 17 && lz == 17 && h == 1) return s(Blocks.SOUL_LANTERN);
                return air();
            }
            case PIPES -> {
                if (h == 0) return s(Blocks.DEEPSLATE_BRICKS);
                if (h >= 4) return h == 4 ? s(lx % 8 == 1 && lz % 8 == 1 ? Blocks.SHROOMLIGHT : Blocks.DEEPSLATE_TILES) : air();
                if (h < 1) return air();
                boolean tunnel = lx % 8 >= 3 && lx % 8 <= 5 || lz % 8 >= 3 && lz % 8 <= 5;
                return tunnel ? air() : s(h == 2 ? Blocks.OXIDIZED_COPPER : Blocks.BRICKS);
            }
            case FOG -> {
                if (h == 0) return s(Blocks.LIGHT_GRAY_CONCRETE_POWDER);
                if (pick == 0 && lx == 16 && lz == 18 && h >= 1 && h <= 9) return s(h == 9 ? Blocks.SEA_LANTERN : Blocks.POLISHED_ANDESITE);
                if (pick == 1 && lz == 18 && (lx == 15 || lx == 18) && h >= 1 && h <= 3) return s(Blocks.DARK_OAK_PLANKS);
                return air();
            }
            case PLAZA -> {
                if (h == 0) return s((lx + lz) % 2 == 0 ? Blocks.SMOOTH_STONE : Blocks.POLISHED_ANDESITE);
                // rows of people with no faces
                if (plot && lx % 4 == 1 && lz % 4 == 1) {
                    if (h == 1) return s(Blocks.ANDESITE_WALL);
                    if (h == 2) return s(Blocks.WHITE_CONCRETE);
                }
                return air();
            }
            case STATIC -> {
                if (h == 0) return s(hash(wx, wz, 9) % 2 == 0 ? Blocks.GRAY_CONCRETE : Blocks.BLACK_CONCRETE);
                if (lx >= 14 && lx <= 20 && lz == 20 && h >= 1 && h <= 5) {
                    boolean frame = lx == 14 || lx == 20 || h == 1 || h == 5;
                    return s(frame ? Blocks.BLACK_WOOL : (hash(wx, h, 12) % 2 == 0 ? Blocks.SEA_LANTERN : Blocks.WHITE_WOOL));
                }
                return air();
            }
            case OVERGROWN -> {
                if (h == 0) return s(Blocks.ROOTED_DIRT);
                if (rim && h >= 1 && h <= 3 && !doorway) return s(Blocks.MOSSY_COBBLESTONE);
                if (h >= 1 && h <= 6 && hash(wx, wz, 14) % 23 == 0) return s(Blocks.OAK_LEAVES).setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
                return air();
            }
            case ABYSS -> {
                if (h <= -1 && h >= -20) return s(Blocks.WATER);
                if (h == -21) return s(Blocks.PRISMARINE);
                if (plot && h == 0) return pick == 0 && !rim ? air() : s(Blocks.DARK_PRISMARINE);
                if (lx == 17 && lz == 17 && h == 1) return s(Blocks.SEA_LANTERN);
                return air();
            }
            case COURT -> {
                if (h == 0) return s(Blocks.RED_NETHER_BRICKS);
                if (plot && lz >= 22 && h >= 1 && h <= 5 - lx % 2) return s(Blocks.DARK_OAK_PLANKS);
                if (lx == 17 && lz == 24 && h >= 1 && h <= 7) return s(Blocks.POLISHED_BLACKSTONE);
                if (plot && lz % 3 == 0 && lz < 20 && lx % 2 == 0 && h == 1) return s(Blocks.DARK_OAK_SLAB);
                if ((lx == 9 || lx == 25) && lz % 4 == 1 && h >= 1 && h <= 8) return s(h == 8 ? Blocks.SHROOMLIGHT : Blocks.BLACKSTONE);
                return air();
            }
            case GLASS -> {
                if (h == 0) return s(Blocks.SMOOTH_QUARTZ);
                if ((lz == 0 || lz == 8) && h >= 1 && h <= 5) return s(lx % 8 == 0 ? Blocks.SEA_LANTERN : Blocks.LIGHT_BLUE_STAINED_GLASS);
                return air();
            }
            case UNWRITTEN -> {
                if (h == 0) return s(Blocks.WHITE_CONCRETE);
                if (lx % 6 == 0 && lz % 6 == 0 && h >= 1 && h <= 2) return s(h == 1 ? Blocks.BARREL : Blocks.WHITE_CARPET);
                return air();
            }
            case CORE -> {
                int dx = lx - 16, dz = lz - 16, d = dx * dx + dz * dz;
                if (h == 0) return s(d < 144 ? Blocks.OBSIDIAN : (hash(wx, wz, 2) % 3 == 0 ? Blocks.CRYING_OBSIDIAN : Blocks.BLACK_CONCRETE));
                if (d >= 140 && d <= 160 && (lx + lz) % 4 == 0 && h >= 1 && h <= 10) return s(h == 10 ? Blocks.SEA_LANTERN : Blocks.OBSIDIAN);
                return air();
            }
        }
        return air();
    }
}
