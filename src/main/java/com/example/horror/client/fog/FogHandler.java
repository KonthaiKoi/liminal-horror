package com.example.horror.client.fog;

import com.example.horror.HorrorMod;
import com.example.horror.dimension.Dim;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Per-layer view distance, plus short closing-in pulses. */
@Mod.EventBusSubscriber(modid = HorrorMod.MODID, value = Dist.CLIENT)
public final class FogHandler {
    private static int left, total;

    private FogHandler() {}

    public static void pulse(int ticks) {
        left = total = ticks;
    }

    public static void clear() {
        left = 0;
    }

    private static float range(Dim dim) {
        return switch (dim.style) {
            case FOG -> 22F;
            case BEDROCK, PIPES, STATIC, ABYSS -> 34F;
            case MAZE, HOUSE, LIBRARY, LAPIS, OVERGROWN, RUINS, CORE -> 52F;
            case ISLANDS, GARDEN, GLASS -> 110F;
            default -> 72F;
        };
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && left > 0 && !Minecraft.getInstance().isPaused()) left--;
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Dim dim = Dim.of(mc.level);
        float far = event.getFarPlaneDistance();
        float near = event.getNearPlaneDistance();
        float target = dim == null ? far : Math.min(far, range(dim));
        if (left > 0) {
            float amount = Mth.sin((float) Math.PI * (1F - left / (float) total));
            target = Mth.lerp(amount, target, Math.min(target, 9F));
        }
        if (target >= far) return;
        event.setNearPlaneDistance(Math.min(near, target * 0.2F));
        event.setFarPlaneDistance(target);
        event.setCanceled(true);
    }
}
