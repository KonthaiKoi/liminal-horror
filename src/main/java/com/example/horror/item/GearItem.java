package com.example.horror.item;

import com.example.horror.data.PlayerData;
import com.example.horror.dimension.Dim;
import com.example.horror.dimension.TravelManager;
import com.example.horror.entity.HorrorEntity;
import com.example.horror.event.Pacing;
import com.example.horror.lore.LoreManager;
import com.example.horror.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Locale;

public class GearItem extends Item {
    public enum Kind {
        RETURN_BEACON(1, 0), DIMENSIONAL_COMPASS(1, 0), ANCHOR_LANTERN(1, 0), TUNING_FORK(1, 0),
        SIGNAL_RECORDER(1, 0), STATIC_DETECTOR(1, 0), SPIRIT_BOX(1, 0), SPIRIT_CAMERA(1, 0), SALT(32, 0), FLASHLIGHT(1, 240), LIGHT_BATTERY(16, 0),
        DREAMCATCHER(1, 8), ETHEREAL_PILLOW(4, 0), SILVER_NUGGET(64, 0), LORE_BOOK(1, 0);

        final int stack;
        final int durability;

        Kind(int stack, int durability) {
            this.stack = stack;
            this.durability = durability;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private final Kind kind;

    public GearItem(Kind kind) {
        super(kind.durability > 0 ? new Item.Properties().durability(kind.durability)
                : new Item.Properties().stacksTo(kind.stack));
        this.kind = kind;
    }

    public static boolean is(ItemStack stack, Kind kind) {
        return stack.getItem() instanceof GearItem g && g.kind == kind;
    }

    public static ItemStack gift(java.util.Random random) {
        Kind[] gifts = {Kind.LIGHT_BATTERY, Kind.SILVER_NUGGET, Kind.SALT};
        Kind pick = gifts[random.nextInt(gifts.length)];
        return ModItems.stack(pick.id(), 2);
    }

    private static void say(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("msg.horror." + key, args), true);
    }

    private static List<HorrorEntity> nearby(ServerPlayer player, double radius) {
        return player.level().getEntitiesOfClass(HorrorEntity.class, player.getBoundingBox().inflate(radius));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user instanceof ServerPlayer player) act(player, stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void act(ServerPlayer player, ItemStack stack) {
        Dim dim = Dim.of(player.level());
        switch (kind) {
            case RETURN_BEACON -> {
                if (dim == null) {
                    say(player, "beacon_fail");
                } else {
                    stack.shrink(1);
                    TravelManager.home(player);
                }
            }
            case DIMENSIONAL_COMPASS -> {
                if (dim == null) {
                    say(player, "nothing");
                    return;
                }
                // fixed warp stands at cell (1,0), sealed at cell (0,1)
                boolean sealed = player.isShiftKeyDown();
                double tx = sealed ? 2.5 : 48.5, tz = sealed ? 48.5 : 2.5;
                double dx = tx - player.getX(), dz = tz - player.getZ();
                String way = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? "East +X" : "West -X") : (dz > 0 ? "South +Z" : "North -Z");
                say(player, "compass", way, (int) Math.sqrt(dx * dx + dz * dz));
            }
            case ANCHOR_LANTERN -> {
                if (dim == null) {
                    TravelManager.saveAnchor(player);
                    say(player, "anchor");
                } else {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 1));
                    player.getCooldowns().addCooldown(this, 2400);
                }
            }
            case TUNING_FORK -> {
                if (dim == null || dim.ring > 3) {
                    say(player, "nothing");
                    return;
                }
                // the number of chimes is the digit this layer holds the clue for
                int index = com.example.horror.dimension.PortalManager.ring(dim.ring).indexOf(dim) % 4;
                int digit = LoreManager.digit(player, dim.ring, index);
                player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS,
                        0.15F, 0.5F + digit * 0.12F);
                say(player, "clue", dim.ring, index + 1, "♪".repeat(digit));
            }
            case SIGNAL_RECORDER -> say(player, "progress", Pacing.day(player), Pacing.phase(player),
                    LoreManager.fragments(player), LoreManager.clueCount(player));
            case STATIC_DETECTOR -> {
                Entity best = null;
                for (HorrorEntity e : nearby(player, 48)) {
                    if (best == null || player.distanceTo(e) < player.distanceTo(best)) best = e;
                }
                if (best == null) say(player, "nothing");
                else say(player, "detector", (int) player.distanceTo(best));
            }
            case FLASHLIGHT -> {
                boolean on = !stack.getOrCreateTag().getBoolean("On");
                stack.getOrCreateTag().putBoolean("On", on);
                player.level().playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.5F, 1.4F);
                if (!on) player.removeEffect(MobEffects.NIGHT_VISION);
            }
            case LIGHT_BATTERY -> {
                for (ItemStack other : player.getInventory().items) {
                    if (other.getItem() instanceof GearItem g && g.kind == Kind.FLASHLIGHT && other.getDamageValue() > 0) {
                        other.setDamageValue(0);
                        stack.shrink(1);
                        return;
                    }
                }
            }
            case ETHEREAL_PILLOW -> {
                if (!TravelManager.onCooldown(player) && TravelManager.travel(player, Dim.DREAMWORLD)) stack.shrink(1);
            }
            case SILVER_NUGGET -> {
                nearby(player, 10).forEach(HorrorEntity::retreat);
                stack.shrink(1);
            }
            case SPIRIT_BOX -> {
                HorrorEntity best = null;
                for (HorrorEntity e : nearby(player, 32)) {
                    if (best == null || player.distanceTo(e) < player.distanceTo(best)) best = e;
                }
                say(player, "box." + (best == null ? "none" : String.valueOf(best.kind().side.ordinal())));
                player.getCooldowns().addCooldown(this, 100);
            }
            case SPIRIT_CAMERA -> {
                for (HorrorEntity e : nearby(player, 24)) {
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
                    if (e.angryAt(player) && e.watchedBy(player)) e.stun(40);
                }
                player.level().playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK,
                        SoundSource.PLAYERS, 1F, 1.8F);
                player.getCooldowns().addCooldown(this, 600);
            }
            case SALT -> {
                net.minecraft.nbt.CompoundTag data = PlayerData.of(player);
                data.putLong("saltUntil", player.level().getGameTime() + 400);
                data.putDouble("saltX", player.getX());
                data.putDouble("saltZ", player.getZ());
                data.remove("haunt");
                for (int i = 0; i < 24; i++) {
                    double a = Math.PI * 2 * i / 24;
                    player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                            player.getX() + Math.cos(a) * 3, player.getY() + 0.1, player.getZ() + Math.sin(a) * 3,
                            1, 0, 0, 0, 0);
                }
                say(player, "cleansed");
                stack.shrink(1);
            }
            case LORE_BOOK -> {
                int pages = Math.min(6, 1 + LoreManager.fragments(player) / 3);
                for (int i = 0; i < pages; i++) {
                    player.sendSystemMessage(Component.translatable("msg.horror.lore." + i));
                }
            }
            case DREAMCATCHER -> { }
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (kind != Kind.FLASHLIGHT || level.isClientSide || !(holder instanceof ServerPlayer player)) return;
        if (!stack.hasTag() || !stack.getTag().getBoolean("On")) return;
        if (!selected && player.getOffhandItem() != stack) return;
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false));
            // drains one point per second while lit, never breaks
            stack.setDamageValue(stack.getDamageValue() + 1);
            if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
                stack.getTag().putBoolean("On", false);
                player.removeEffect(MobEffects.NIGHT_VISION);
            }
        }
    }

    public static boolean useDreamcatcher(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof GearItem g && g.kind == Kind.DREAMCATCHER) {
                stack.setDamageValue(stack.getDamageValue() + 1);
                if (stack.getDamageValue() >= stack.getMaxDamage()) stack.shrink(1);
                PlayerData.of(player).putBoolean("dreamGuarded", true);
                return true;
            }
        }
        return false;
    }
}
