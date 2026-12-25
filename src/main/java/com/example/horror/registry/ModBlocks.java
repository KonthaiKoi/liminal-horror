package com.example.horror.registry;

import com.example.horror.HorrorMod;
import com.example.horror.block.CipherLockBlock;
import com.example.horror.block.MemoryPaneBlock;
import com.example.horror.block.StationBlock;
import com.example.horror.block.WarpBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, HorrorMod.MODID);

    public static final RegistryObject<Block> WARP = BLOCKS.register("warp", () -> new WarpBlock(props(10)));
    public static final RegistryObject<Block> CIPHER_LOCK = BLOCKS.register("cipher_lock", () -> new CipherLockBlock(props(7)));
    public static final RegistryObject<Block> CLUE_STONE = BLOCKS.register("clue_stone",
            () -> new StationBlock(props(5), StationBlock.Type.CLUE));
    public static final RegistryObject<Block> MEMORY_SHARD = BLOCKS.register("memory_shard",
            () -> new StationBlock(props(12), StationBlock.Type.SHARD));
    public static final RegistryObject<Block> ENDING_GATE = BLOCKS.register("ending_gate",
            () -> new StationBlock(props(15), StationBlock.Type.GATE));
    public static final RegistryObject<Block> MEMORY_PANE = BLOCKS.register("memory_pane", () -> new MemoryPaneBlock(props(9)));

    private static BlockBehaviour.Properties props(int light) {
        return BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).lightLevel(s -> light).noLootTable();
    }

    private ModBlocks() {}
}
