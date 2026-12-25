package com.example.horror.event;

import com.example.horror.HorrorMod;
import com.example.horror.config.ModConfig;
import com.example.horror.data.PlayerData;
import com.example.horror.dimension.Dim;
import com.example.horror.dimension.PortalManager;
import com.example.horror.dimension.TravelManager;
import com.example.horror.entity.EntityKind;
import com.example.horror.entity.HorrorEntity;
import com.example.horror.entity.Trait;
import com.example.horror.item.GearItem;
import com.example.horror.lore.Endings;
import com.example.horror.net.Network;
import com.example.horror.registry.ModEntities;
import com.example.horror.util.Spots;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Server-side pacing: what happens to whom, and when. */
@Mod.EventBusSubscriber(modid = HorrorMod.MODID)
public final class Director {
    private static final Random RANDOM = new Random();

    private Director() {}

    public static boolean spawn(ServerPlayer player, EntityKind kind) {
        if (!ModConfig.ENTITIES.get() || player.level().getDifficulty() == Difficulty.PEACEFUL
                || player.isSpectator()) return false;
        int limit = kind == EntityKind.ACCUSER ? 1 : 4;
        List<HorrorEntity> near = player.level().getEntitiesOfClass(HorrorEntity.class,
                player.getBoundingBox().inflate(64), e -> kind != EntityKind.ACCUSER || e.kind() == kind);
        if (near.size() >= limit) return false;
        BlockPos spot = kind == EntityKind.DEMONIC_FISH && player.isInWater()
                ? player.blockPosition().offset(RANDOM.nextInt(13) - 6, -4, RANDOM.nextInt(13) - 6)
                : Spots.find(player.level(), player, RANDOM, 10, 26, true);
        if (spot == null) return false;
        HorrorEntity mob = ModEntities.type(kind).create(player.level());
        if (mob == null) return false;
        double y = spot.getY() + (kind.has(Trait.FLYER) ? 2 : 0);
        mob.moveTo(spot.getX() + 0.5, y, spot.getZ() + 0.5, RANDOM.nextFloat() * 360F, 0F);
        return player.serverLevel().addFreshEntity(mob);
    }

    public static void meta(ServerPlayer player, int phase) {
        if (!ModConfig.META_HORROR.get()) return;
        List<MetaEvent> pool = Arrays.stream(MetaEvent.values()).filter(e -> e.minPhase <= phase).toList();
        if (!pool.isEmpty()) Network.send(player, pool.get(RANDOM.nextInt(pool.size())), RANDOM.nextLong());
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % 20 != 0) return;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (!player.isAlive() || player.isSpectator()) continue;
            tick(player);
        }
    }

    private static void tick(ServerPlayer player) {
        CompoundTag data = PlayerData.of(player);
        Dim dim = Dim.of(player.level());
        int phase = Pacing.phase(player);
        int effective = dim == null ? phase : Math.max(phase, Math.min(4, dim.ring + 1));
        boolean overworld = player.level().dimension() == Level.OVERWORLD;
        if (dim == null && (!overworld || phase == 0)) return; // the first days are ordinary

        if (ModConfig.ANOMALIES.get()) {
            int wait = data.getInt("nextMeta") - 1;
            if (wait <= 0) {
                meta(player, effective);
                double base = 30 + RANDOM.nextInt(90) - effective * 6;
                wait = (int) Math.max(8, base / ModConfig.FREQUENCY.get());
            }
            data.putInt("nextMeta", wait);
        }

        if (dim != null) {
            if (player.tickCount % 200 < 20 && RANDOM.nextInt(3) != 0) {
                String[] roster = dim.roster();
                spawn(player, EntityKind.valueOf(roster[RANDOM.nextInt(roster.length)]));
            }
            return;
        }

        // whatever marked you keeps coming at night until you use salt
        if (data.contains("haunt") && player.level().isNight() && RANDOM.nextInt(90) == 0) {
            for (EntityKind kind : EntityKind.values()) {
                if (kind.id().equals(data.getString("haunt"))) spawn(player, kind);
            }
        }

        // overworld bleed
        if (phase >= 2 && RANDOM.nextInt(240) == 0
                && (player.level().isNight() || player.level().getMaxLocalRawBrightness(player.blockPosition()) < 7)) {
            EntityKind[] bleed = {EntityKind.SILHOUETTE, EntityKind.WANDERER, EntityKind.SOMEONE,
                    EntityKind.FOLLOWER, EntityKind.LURKER, EntityKind.PALE_CAT, EntityKind.MOURNER};
            spawn(player, bleed[RANDOM.nextInt(phase >= 3 ? bleed.length : 2)]);
        }
        if (ModConfig.BLEED.get() && RANDOM.nextInt(400 - phase * 60) == 0) Bleed.appear(player, RANDOM);
        if (phase >= 3 && ModConfig.DIMENSION_SLIPS.get() && player.isUnderWater()
                && player.getY() < player.level().getSeaLevel() - 12 && RANDOM.nextInt(12) == 0
                && !TravelManager.onCooldown(player)) {
            TravelManager.travel(player, Dim.SUNKEN_RESERVOIR);
        }
        if (ModConfig.WORLD_DELETION_ENDING.get() && !data.contains("ending")
                && Pacing.day(player) > ModConfig.PHASE_4_DAY.get() + 7) {
            Endings.finish(player, "deletion");
        }
    }

    /** Waking up is sometimes waking up somewhere else. */
    public static void afterSleep(ServerPlayer player) {
        if (!ModConfig.DIMENSION_SLIPS.get() || player.level().dimension() != Level.OVERWORLD
                || Pacing.phase(player) < 1 || RANDOM.nextInt(4) != 0) return;
        if (GearItem.useDreamcatcher(player)) return;
        PlayerData.of(player).putBoolean("pendingSlip", true);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 40 != 0 || player.isSleeping()) return;
        CompoundTag data = PlayerData.of(player);
        if (data.getBoolean("pendingSlip")) {
            data.remove("pendingSlip");
            TravelManager.travel(player, PortalManager.randomIn(1));
        }
    }
}
