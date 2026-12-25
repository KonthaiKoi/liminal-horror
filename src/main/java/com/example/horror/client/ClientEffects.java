package com.example.horror.client;

import com.example.horror.HorrorMod;
import com.example.horror.client.fog.FogHandler;
import com.example.horror.client.sound.Sounds;
import com.example.horror.config.ModConfig;
import com.example.horror.entity.HorrorEntity;
import com.example.horror.event.MetaEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Everything the player sees that is not quite there. Client only; changes no game state. */
@Mod.EventBusSubscriber(modid = HorrorMod.MODID, value = Dist.CLIENT)
public final class ClientEffects {
    private static final class Ghost {
        BlockPos pos;
        BlockState fake;
        BlockState real;
        int ticks;
    }

    private static final List<Ghost> GHOSTS = new ArrayList<>();
    private static int face, noise, hotbar, hotbarSlot, eyes, tab, tilt, shake, control, ticks;
    private static float tiltSign = 1F, nearness;
    private static ClientLevel lastLevel;

    private ClientEffects() {}

    private static void ghost(ClientLevel level, BlockPos pos, BlockState fake, int duration) {
        for (Ghost g : GHOSTS) if (g.pos.equals(pos)) return;
        Ghost g = new Ghost();
        g.pos = pos.immutable();
        g.fake = fake;
        g.real = level.getBlockState(pos);
        g.ticks = duration;
        GHOSTS.add(g);
        level.setBlock(g.pos, fake, 18);
    }

    private static void clear(ClientLevel level) {
        if (level != null) {
            for (Ghost g : GHOSTS) if (level.getBlockState(g.pos) == g.fake) level.setBlock(g.pos, g.real, 18);
        }
        GHOSTS.clear();
        face = noise = hotbar = eyes = tab = tilt = shake = control = 0;
        Sounds.clear();
        FogHandler.clear();
    }

    private static Component line(String key, Object... args) {
        return Component.translatable("msg.horror." + key, args);
    }

    private static Vec3 around(Vec3 c, Random r, double min, double max) {
        double a = r.nextDouble() * Math.PI * 2, d = min + r.nextDouble() * (max - min);
        return c.add(Math.cos(a) * d, 0, Math.sin(a) * d);
    }

    public static void handle(int id, long seed) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null) return;
        if (id < 0) {
            clear(level);
            return;
        }
        Random r = new Random(seed);
        Vec3 here = player.position();
        Vec3 behind = here.subtract(player.getViewVector(1F).multiply(1, 0, 1).normalize().scale(3));
        switch (MetaEvent.values()[id]) {
            case FOOTSTEPS -> {
                for (int i = 0; i < 4; i++) Sounds.later(5 + i * 9, "block.stone.step", behind, 0.6F, 0.8F);
            }
            case KNOCK -> {
                Vec3 at = around(here, r, 5, 8);
                for (int i = 0; i < 3; i++) Sounds.later(1 + i * 12, "block.wood.hit", at, 1.3F, 0.5F);
            }
            case SILENCE -> Sounds.silence(160 + r.nextInt(200));
            case WHISPER -> {
                mc.gui.setOverlayMessage(line("whisper." + r.nextInt(8), player.getName()), false);
                Sounds.later(1, "ambient.cave", behind, 0.8F, 0.6F);
            }
            case LIGHT_OUT -> {
                BlockPos c = player.blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(c.offset(-7, -2, -7), c.offset(7, 4, 7))) {
                    BlockState s = level.getBlockState(p);
                    if (s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN)
                            || s.is(Blocks.REDSTONE_TORCH)) {
                        ghost(level, p, Blocks.AIR.defaultBlockState(), 60);
                    }
                }
                FogHandler.pulse(60);
            }
            case STATIC -> {
                noise = 70;
                for (int i = 0; i < 5; i++) Sounds.later(1 + i * 8, "block.note_block.snare", here, 0.25F, 0.5F);
            }
            case DOOR -> {
                BlockPos c = player.blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(c.offset(-8, -2, -8), c.offset(8, 3, 8))) {
                    BlockState s = level.getBlockState(p);
                    if (s.is(BlockTags.WOODEN_DOORS) && p.distSqr(c) > 9) {
                        ghost(level, p, s.setValue(BlockStateProperties.OPEN, !s.getValue(BlockStateProperties.OPEN)), 160);
                        Sounds.later(1, "block.wooden_door.open", Vec3.atCenterOf(p), 0.9F, 0.8F);
                    }
                }
            }
            case FIGURE_AUDIO -> {
                Vec3 at = around(here, r, 6, 12);
                Sounds.later(1, "entity.enderman.stare", at, 0.4F, 0.5F);
                Sounds.later(40, "entity.player.breath", behind, 1F, 0.7F);
                FogHandler.pulse(100);
            }
            // invented name only, never a real player
            case FAKE_JOIN -> mc.gui.getChat().addMessage(line("chat.0", player.getName()));
            case FAKE_LEAVE -> mc.gui.getChat().addMessage(line("chat.1", player.getName()));
            case CHAT -> mc.gui.getChat().addMessage(line("chat." + (2 + r.nextInt(4)), player.getName()));
            case TAB_GHOST -> tab = 2400;
            case HOTBAR -> {
                hotbar = 100;
                hotbarSlot = r.nextInt(9);
            }
            case INVENTORY_EYES -> eyes = 1200;
            case TILT -> {
                tilt = 160;
                tiltSign = r.nextBoolean() ? 1F : -1F;
            }
            case SHAKE -> {
                shake = 50;
                Sounds.later(1, "entity.generic.explode", around(here, r, 20, 30), 0.8F, 0.5F);
            }
            case TITLE -> {
                mc.gui.setTimes(10, 30, 15);
                mc.gui.setTitle(line("title." + r.nextInt(4)));
            }
            case JUMPSCARE -> {
                if (ModConfig.JUMPSCARES.get()) {
                    face = 18;
                    Sounds.later(1, "entity.enderman.scream", here, 0.8F, 0.5F);
                }
            }
            case CONTROL -> control = 50;
            case FAKE_DEATH -> {
                if (ModConfig.JUMPSCARES.get() && mc.screen == null) mc.setScreen(new FakeDeathScreen());
            }
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != lastLevel) {
            // the old world is gone, nothing to restore there
            GHOSTS.clear();
            lastLevel = mc.level;
        }
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        ticks++;
        if (face > 0) face--;
        if (noise > 0) noise--;
        if (hotbar > 0) hotbar--;
        if (eyes > 0) eyes--;
        if (tab > 0) tab--;
        if (tilt > 0) tilt--;
        if (shake > 0) shake--;
        if (control > 0) control--;
        GHOSTS.removeIf(g -> {
            if (--g.ticks > 0) return false;
            if (mc.level.getBlockState(g.pos) == g.fake) mc.level.setBlock(g.pos, g.real, 18);
            return true;
        });
        if (ticks % 10 == 0) {
            float best = 0F;
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof HorrorEntity) best = Math.max(best, 1F - e.distanceTo(mc.player) / 18F);
            }
            nearness = best;
        }
        if (nearness > 0.15F && ticks % Math.max(12, (int) (36 - nearness * 28)) == 0) {
            Sounds.later(1, "entity.warden.heartbeat", mc.player.position(), 0.3F + nearness * 0.4F, 1F);
        }
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        if (Minecraft.getInstance().screen != null || !ModConfig.CAMERA_SHAKE.get()) return;
        if (tilt > 0) {
            event.setRoll(event.getRoll() + tiltSign * 12F * (float) Math.sin(Math.PI * tilt / 160.0));
        }
        if (shake > 0) {
            double t = System.currentTimeMillis() / 45.0;
            float amount = shake / 50F * 1.4F;
            event.setYaw(event.getYaw() + (float) Math.sin(t) * amount);
            event.setPitch(event.getPitch() + (float) Math.cos(t * 1.3) * amount);
        }
    }

    /** Off by default; only while standing on the ground. */
    @SubscribeEvent
    public static void input(MovementInputUpdateEvent event) {
        if (control > 0 && ModConfig.CONTROL_TRICKS.get() && event.getEntity().onGround()) {
            event.getInput().leftImpulse *= -1F;
        }
    }

    @SubscribeEvent
    public static void tabList(RenderGuiOverlayEvent.Post event) {
        if (tab <= 0 || !event.getOverlay().id().equals(VanillaGuiOverlay.PLAYER_LIST.id())) return;
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.keyPlayerList.isDown()) return;
        int w = event.getWindow().getGuiScaledWidth();
        event.getGuiGraphics().fill(w / 2 - 50, 30, w / 2 + 50, 40, 0x80000000);
        event.getGuiGraphics().drawString(mc.font, "???", w / 2 - 46, 31, 0x777777);
    }

    @SubscribeEvent
    public static void overlay(RenderGuiEvent.Post event) {
        GuiGraphics g = event.getGuiGraphics();
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();
        float strength = Math.max(nearness, noise > 0 ? 0.7F : 0F);
        if (strength > 0.1F) {
            Random r = new Random(ticks / 3);
            int alpha = (int) (strength * 80) << 24;
            for (int i = 0; i < 160 * strength; i++) {
                int x = r.nextInt(w), y = r.nextInt(h);
                g.fill(x, y, x + 1 + r.nextInt(6), y + 1, alpha | (r.nextBoolean() ? 0xAAAAAA : 0x000000));
            }
            for (int i = 0; i < 12; i++) {
                int edge = (int) ((12 - i) * strength * 7) << 24;
                g.fill(0, i * 4, w, i * 4 + 4, edge);
                g.fill(0, h - i * 4 - 4, w, h - i * 4, edge);
            }
        }
        if (hotbar > 0) g.renderOutline(w / 2 - 92 + hotbarSlot * 20, h - 23, 24, 24, 0xFFFF3030);
        if (face > 0) face(g, w, h);
    }

    /** A face made of rectangles, shown once and faded; never strobes. */
    private static void face(GuiGraphics g, int w, int h) {
        int a = (int) (Math.min(1F, face / 8F) * 235) << 24;
        g.fill(0, 0, w, h, a);
        int cx = w / 2, cy = h / 2, size = h / 3 + (18 - face) * 2;
        for (int y = -size; y < size; y += 3) {
            int half = (int) (size * 0.7 * Math.sqrt(1 - (double) y * y / ((double) size * size)));
            g.fill(cx - half, cy + y, cx + half, cy + y + 3, a | 0xD8D4CC);
        }
        int eye = size / 5;
        g.fill(cx - eye * 2, cy - eye * 2, cx - eye / 2, cy, a);
        g.fill(cx + eye / 2, cy - eye * 2 + eye / 3, cx + eye * 2, cy + eye / 3, a);
        g.fill(cx - eye, cy - eye, cx - eye + 3, cy - eye + 3, a | 0xFF0000);
        g.fill(cx - eye, cy + eye, cx + eye, cy + size * 3 / 4, a);
    }

    @SubscribeEvent
    public static void inventory(ScreenEvent.Render.Post event) {
        if (eyes <= 0 || ticks % 90 > 70 || !(event.getScreen() instanceof AbstractContainerScreen<?>)) return;
        GuiGraphics g = event.getGuiGraphics();
        int x = 14, y = event.getScreen().height / 2;
        int look = Math.max(0, Math.min(4, event.getMouseX() * 5 / Math.max(1, event.getScreen().width)));
        for (int i = 0; i < 2; i++) {
            g.fill(x + i * 14, y, x + i * 14 + 6, y + 3, 0xFFFFFFFF);
            g.fill(x + i * 14 + look, y, x + i * 14 + look + 2, y + 3, 0xFF000000);
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        clear(Minecraft.getInstance().level);
    }
}
