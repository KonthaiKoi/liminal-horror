package com.example.horror.event;

import com.example.horror.HorrorMod;
import com.example.horror.data.PlayerData;
import com.example.horror.dimension.Dim;
import com.example.horror.dimension.Layouts;
import com.example.horror.dimension.TravelManager;
import com.example.horror.entity.EntityKind;
import com.example.horror.entity.HorrorEntity;
import com.example.horror.item.WardItem;
import com.example.horror.net.Network;
import com.example.horror.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

/** Wards, death inside the layers, sleep and vanilla monster suppression. */
@Mod.EventBusSubscriber(modid = HorrorMod.MODID)
public final class Protection {
    private Protection() {}

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getSource().getEntity() instanceof HorrorEntity attacker)) return;
        CompoundTag salt = PlayerData.of(player);
        double sx = player.getX() - salt.getDouble("saltX"), sz = player.getZ() - salt.getDouble("saltZ");
        if (salt.getLong("saltUntil") > player.level().getGameTime() && sx * sx + sz * sz < 9
                && attacker.kind() != EntityKind.ACCUSER) {
            event.setCanceled(true);
            attacker.retreat();
            return;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (!(stack.getItem() instanceof WardItem ward) || player.getCooldowns().isOnCooldown(ward)) continue;
            event.setCanceled(true);
            int ticks = ward.stunSeconds * 20;
            player.level().getEntitiesOfClass(HorrorEntity.class, player.getBoundingBox().inflate(12))
                    .forEach(e -> e.stun(ticks));
            if (attacker.kind() != EntityKind.ACCUSER) attacker.vanish();
            // one cooldown for every tier, so swapping wards does not help
            for (RegistryObject<net.minecraft.world.item.Item> item : ModItems.ALL) {
                if (item.get() instanceof WardItem) player.getCooldowns().addCooldown(item.get(), 1200);
            }
            player.displayClientMessage(Component.translatable("msg.horror.ward"), true);
            return;
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof HorrorEntity mob && mob.kind() == EntityKind.ACCUSER) {
            for (ServerPlayer p : mob.getServer().getPlayerList().getPlayers()) {
                if (p.level() == mob.level() && p.distanceTo(mob) < 80) PlayerData.of(p).putBoolean("bossDefeated", true);
            }
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player) || Dim.of(player.level()) == null) return;
        // Dying does not get you out: you wake at the entrance, a little less yourself.
        event.setCanceled(true);
        player.setHealth(player.getMaxHealth() * 0.5F);
        player.clearFire();
        player.fallDistance = 0F;
        CompoundTag data = PlayerData.of(player);
        data.putInt("corruption", data.getInt("corruption") + 1);
        int deaths = data.getInt("deaths") + 1;
        data.putInt("deaths", deaths);
        Network.cleanup(player);
        if (deaths % 3 == 0) TravelManager.home(player);
        else player.teleportTo(4.5, Layouts.FLOOR + 1, 4.5);
    }

    @SubscribeEvent
    public static void onSleep(PlayerSleepInBedEvent event) {
        if (Dim.of(event.getEntity().level()) != null) event.setResult(Player.BedSleepingProblem.OTHER_PROBLEM);
    }

    @SubscribeEvent
    public static void onWake(PlayerWakeUpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Director.afterSleep(player);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && !event.loadedFromDisk() && event.getEntity() instanceof Enemy
                && Dim.of(event.getLevel()) != null) {
            event.setCanceled(true);
        }
    }
}
