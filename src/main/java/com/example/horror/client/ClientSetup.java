package com.example.horror.client;

import com.example.horror.HorrorMod;
import com.example.horror.client.renderer.HorrorRenderer;
import com.example.horror.entity.EntityKind;
import com.example.horror.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HorrorMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        for (EntityKind kind : EntityKind.values()) {
            event.registerEntityRenderer(ModEntities.type(kind), HorrorRenderer::new);
        }
    }
}
