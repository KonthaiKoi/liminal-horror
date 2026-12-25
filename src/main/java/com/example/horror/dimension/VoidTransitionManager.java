package com.example.horror.dimension;

import com.example.horror.HorrorMod;
import com.example.horror.data.PlayerData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Falling is not an exit: it reroutes. After repeated falls the player is sent to the anchor. */
@Mod.EventBusSubscriber(modid = HorrorMod.MODID)
public final class VoidTransitionManager {
    private VoidTransitionManager() {}

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.isSpectator() || !player.isAlive()) return;
        Dim dim = Dim.of(player.level());
        if (dim == null) return;
        double threshold = dim.style == Dim.Style.ABYSS ? 30 : Layouts.FLOOR - 20;
        if (player.getY() > threshold) return;
        CompoundTag data = PlayerData.of(player);
        long now = player.server.overworld().getGameTime();
        int falls = now - data.getLong("lastFall") < 1200 ? data.getInt("falls") + 1 : 1;
        data.putInt("falls", falls);
        data.putLong("lastFall", now);
        if (falls >= 3 || !TravelManager.travel(player, PortalManager.next(dim))) {
            data.putInt("falls", 0);
            TravelManager.home(player);
        }
    }
}
