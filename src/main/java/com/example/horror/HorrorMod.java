package com.example.horror;

import com.example.horror.config.ModConfig;
import com.example.horror.net.Network;
import com.example.horror.registry.ModBlocks;
import com.example.horror.registry.ModEntities;
import com.example.horror.registry.ModItems;
import com.example.horror.registry.ModSounds;
import com.example.horror.registry.ModWorldgen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import software.bernie.geckolib.GeckoLib;

/** Common entry point. Must never reference client classes. */
@Mod(HorrorMod.MODID)
public class HorrorMod {
    public static final String MODID = "horror";

    public HorrorMod() {
        GeckoLib.initialize();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModWorldgen.GENERATORS.register(modBus);
        modBus.addListener(ModEntities::attributes);
        ModConfig.register();
        Network.register();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
