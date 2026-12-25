package com.example.horror.registry;

import com.example.horror.HorrorMod;
import com.example.horror.dimension.LiminalGenerator;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModWorldgen {
    public static final DeferredRegister<Codec<? extends ChunkGenerator>> GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, HorrorMod.MODID);
    public static final RegistryObject<Codec<? extends ChunkGenerator>> LIMINAL =
            GENERATORS.register("liminal", () -> LiminalGenerator.CODEC);

    private ModWorldgen() {}
}
