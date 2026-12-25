package com.example.horror.entity;

import com.example.horror.config.ModConfig;
import com.example.horror.data.PlayerData;
import com.example.horror.dimension.Dim;
import com.example.horror.entity.friend.FriendBrain;
import com.example.horror.entity.hunter.HunterBrain;
import com.example.horror.entity.mimic.MimicBrain;
import com.example.horror.entity.observer.NeutralBrain;
import com.example.horror.entity.observer.ObserverBrain;
import com.example.horror.entity.spatial.SpatialBrain;
import com.example.horror.item.GearItem;
import com.example.horror.util.Spots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Random;
import java.util.UUID;

/** IDLE -> OBSERVING -> STALKING -> CHASE -> RETREAT, run on the server. Never saved. */
public class HorrorEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Integer> STATE =
            SynchedEntityData.defineId(HorrorEntity.class, EntityDataSerializers.INT);
    public final Random rng = new Random();

    private final EntityKind kind;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int stateTicks;
    private int lostTicks;
    private int attackWait;
    private int stunTicks;
    private int life;
    private ServerBossEvent boss;
    public int specialWait = 100;
    private UUID grudge;
    private boolean gifted;

    public HorrorEntity(EntityType<? extends HorrorEntity> type, Level level, EntityKind kind) {
        super(type, level);
        this.kind = kind;
        goalSelector.addGoal(0, new FloatGoal(this));
        if (kind.has(Trait.FLYER)) setNoGravity(true);
        if (kind.brain == EntityKind.Brain.BOSS && !level.isClientSide) {
            boss = new ServerBossEvent(Component.translatable("entity.horror.accuser"),
                    BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
        }
    }

    public EntityKind kind() {
        return kind;
    }

    public static AttributeSupplier.Builder attributes(EntityKind kind) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, kind.health)
                .add(Attributes.MOVEMENT_SPEED, kind.speed)
                .add(Attributes.ATTACK_DAMAGE, Math.max(1, kind.damage))
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STATE, 0);
    }

    public AiState state() {
        return AiState.values()[entityData.get(STATE)];
    }

    public void setState(AiState next) {
        if (state() == next) return;
        entityData.set(STATE, next.ordinal());
        stateTicks = 0;
    }

    public int stateTicks() {
        return stateTicks;
    }

    // ---------- senses ----------

    /** Hiding works: sneak in the dark and stay more than three blocks away. */
    public boolean detects(ServerPlayer p) {
        double distance = distanceTo(p);
        if (kind.has(Trait.OMNISCIENT) && ModConfig.OMNISCIENT_PRESSURE.get()) return distance < 64;
        if (p.isShiftKeyDown() && level().getMaxLocalRawBrightness(p.blockPosition()) <= 4 && distance > 3) return false;
        double range = p.isSprinting() ? 48 : (p.isShiftKeyDown() ? 10 : 32);
        return distance < range && hasLineOfSight(p);
    }

    public boolean watchedBy(ServerPlayer p) {
        Vec3 to = position().add(0, getBbHeight() * 0.6, 0).subtract(p.getEyePosition()).normalize();
        return p.getViewVector(1F).dot(to) > 0.65 && p.hasLineOfSight(this);
    }

    private ServerPlayer findPrey() {
        ServerPlayer best = null;
        for (ServerPlayer p : ((ServerLevel) level()).players()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive() || distanceToSqr(p) > 64 * 64) continue;
            if (best == null || distanceToSqr(p) < distanceToSqr(best)) best = p;
        }
        return best;
    }

    /** Hostile creatures are always angry; neutral ones only at someone who provoked them. */
    public boolean angryAt(ServerPlayer p) {
        if (kind.side == EntityKind.Side.HOSTILE) return true;
        if (kind.side == EntityKind.Side.FRIENDLY) return false;
        return p.getUUID().equals(grudge)
                || PlayerData.of(p).getLong("grudge_" + kind.id()) > level().getServer().overworld().getGameTime();
    }

    public void forgive(ServerPlayer p) {
        grudge = null;
        PlayerData.of(p).remove("grudge_" + kind.id());
        setState(AiState.OBSERVING);
    }

    // ---------- actions ----------

    public void voice(String name, float volume, float pitch) {
        level().playSound(null, blockPosition(), SoundEvent.createVariableRangeEvent(new ResourceLocation(name)),
                SoundSource.HOSTILE, volume, pitch);
    }

    public void chase(ServerPlayer prey, double speed) {
        if (kind.has(Trait.FLYER) || (kind.has(Trait.SWIMMER) && isInWater())) {
            Vec3 to = prey.getEyePosition().subtract(position()).normalize().scale(kind.speed * 0.55 * speed);
            setDeltaMovement(to);
            setYRot((float) (Math.atan2(to.z, to.x) * 180 / Math.PI) - 90F);
            setYBodyRot(getYRot());
        } else if (tickCount % 10 == 0) {
            getNavigation().moveTo(prey, speed);
        }
    }

    public void halt() {
        getNavigation().stop();
        if (isNoGravity()) setDeltaMovement(Vec3.ZERO);
    }

    public boolean blink(ServerPlayer prey, int min, int max) {
        BlockPos spot = Spots.find(level(), prey, rng, min, max, true);
        if (spot == null) return false;
        smoke();
        getNavigation().stop();
        teleportTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
        return true;
    }

    public void smoke() {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + getBbHeight() / 2, getZ(),
                    30, 0.3, 0.7, 0.3, 0.01);
        }
    }

    public void vanish() {
        smoke();
        discard();
    }

    public void retreat() {
        if (kind.brain != EntityKind.Brain.BOSS) setState(AiState.RETREAT);
    }

    public void stun(int ticks) {
        stunTicks = Math.max(stunTicks, ticks);
        halt();
        setState(AiState.IDLE);
    }

    // ---------- tick ----------

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (level().getDifficulty() == Difficulty.PEACEFUL || !ModConfig.ENTITIES.get()) {
            discard();
            return;
        }
        if (boss != null) boss.setProgress(getHealth() / getMaxHealth());
        life++;
        stateTicks++;
        if (attackWait > 0) attackWait--;
        if (specialWait > 0) specialWait--;
        if (stunTicks > 0) {
            stunTicks--;
            halt();
            return;
        }
        ServerPlayer prey = findPrey();
        if (kind.brain != EntityKind.Brain.BOSS && (life > 2400 || (prey == null && life > 200))) {
            vanish();
            return;
        }
        if (prey == null) return;
        // Fairness: no attacks on someone who is inside a menu.
        if (prey.containerMenu != prey.inventoryMenu) {
            halt();
            return;
        }
        if (kind.side == EntityKind.Side.FRIENDLY) {
            getLookControl().setLookAt(prey, 60F, 60F);
            FriendBrain.tick(this, prey, distanceTo(prey));
            if (!isRemoved() && life > 1500) vanish();
            return;
        }
        boolean seen = detects(prey);
        lostTicks = seen ? 0 : lostTicks + 1;
        if (state() == AiState.RETREAT) {
            if (tickCount % 10 == 0) {
                Vec3 away = position().add(position().subtract(prey.position()).normalize().scale(10));
                getNavigation().moveTo(away.x, away.y, away.z, 1.2);
            }
            if (stateTicks > 60) vanish();
            return;
        }
        if (state() == AiState.IDLE) {
            if (seen) setState(AiState.OBSERVING);
            return;
        }
        getLookControl().setLookAt(prey, 60F, 60F);
        double distance = distanceTo(prey);
        if (!angryAt(prey)) {
            NeutralBrain.tick(this, prey, distance);
            return;
        }
        if (kind.side == EntityKind.Side.NEUTRAL) setState(AiState.CHASE);
        if (kind.side == EntityKind.Side.NEUTRAL
                && (kind.brain == EntityKind.Brain.OBSERVER || kind.brain == EntityKind.Brain.TRICKSTER)) {
            chase(prey, 1.1);
        } else switch (kind.brain) {
            case OBSERVER, TRICKSTER -> ObserverBrain.tick(this, prey, distance);
            case FRIEND -> { }
            case HUNTER -> HunterBrain.tick(this, prey, distance);
            case MIMIC -> MimicBrain.tick(this, prey, distance);
            case SPATIAL, BOSS -> SpatialBrain.tick(this, prey, distance);
        }
        if (isRemoved()) return;
        // Evade: break line of sight long enough and it gives up.
        if (state() == AiState.CHASE && lostTicks > 120 && kind.brain != EntityKind.Brain.BOSS) retreat();
        if (state() == AiState.CHASE && kind.damage > 0 && attackWait == 0
                && distance < getBbWidth() + 1.5 && hasLineOfSight(prey)) {
            strike(prey);
        }
    }

    private void strike(ServerPlayer prey) {
        attackWait = 40;
        swing(InteractionHand.MAIN_HAND);
        if (!ModConfig.ENTITY_DAMAGE.get()) {
            retreat();
            return;
        }
        boolean landed = prey.hurt(damageSources().mobAttack(this), kind.damage);
        // some hostile things do not stay behind when you go home
        if (landed && kind.side == EntityKind.Side.HOSTILE && kind.brain != EntityKind.Brain.BOSS
                && Dim.of(level()) != null && rng.nextInt(6) == 0) {
            PlayerData.of(prey).putString("haunt", kind.id());
            prey.displayClientMessage(Component.translatable("msg.horror.haunted"), true);
        }
        if (landed && !isRemoved()
                && kind.brain != EntityKind.Brain.BOSS && rng.nextInt(3) == 0) {
            retreat();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && kind.side == EntityKind.Side.FRIENDLY
                && source.getEntity() instanceof ServerPlayer attacker) {
            // hurting a friend leaves a mark on you
            PlayerData.of(attacker).putInt("corruption", PlayerData.of(attacker).getInt("corruption") + 2);
            vanish();
            return false;
        }
        boolean hit = super.hurt(source, amount);
        if (hit && !level().isClientSide && kind.side == EntityKind.Side.NEUTRAL
                && source.getEntity() instanceof ServerPlayer attacker) {
            grudge = attacker.getUUID();
            // the whole kind remembers for one in-game day
            PlayerData.of(attacker).putLong("grudge_" + kind.id(),
                    level().getServer().overworld().getGameTime() + 24000L);
            attacker.displayClientMessage(Component.translatable("msg.horror.grudge"), true);
        }
        if (hit && !level().isClientSide && isAlive() && source.getEntity() instanceof ServerPlayer player) {
            if (state() != AiState.CHASE) setState(AiState.CHASE);
            if (rng.nextInt(5) == 0) blink(player, 3, 7);
        }
        return hit;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer server) || hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        ItemStack held = server.getItemInHand(hand);
        if (kind.side == EntityKind.Side.NEUTRAL && GearItem.is(held, GearItem.Kind.SILVER_NUGGET)) {
            held.shrink(1);
            forgive(server);
            server.displayClientMessage(Component.translatable("msg.horror.forgiven"), true);
        } else if (kind == EntityKind.CARETAKER && !gifted) {
            gifted = true;
            server.getInventory().placeItemBackInInventory(GearItem.gift(rng));
            server.heal(8F);
            server.displayClientMessage(Component.translatable("msg.horror.gift"), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean onClimbable() {
        return kind.has(Trait.CLIMBER) ? horizontalCollision : super.onClimbable();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return kind.brain != EntityKind.Brain.BOSS;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (boss != null) boss.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (boss != null) boss.removePlayer(player);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvent.createVariableRangeEvent(new ResourceLocation("entity.enderman.hurt"));
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvent.createVariableRangeEvent(new ResourceLocation("entity.warden.death"));
    }

    // ---------- animation ----------

    private RawAnimation loop(String name) {
        return RawAnimation.begin().thenLoop("animation." + kind.id() + "." + name);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, event -> {
            if (event.isMoving()) return event.setAndContinue(loop(state() == AiState.CHASE ? "chase" : "walk"));
            return event.setAndContinue(loop(state() == AiState.STALKING ? "stare" : "idle"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
