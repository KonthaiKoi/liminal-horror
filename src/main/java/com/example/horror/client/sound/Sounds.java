package com.example.horror.client.sound;

import com.example.horror.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Vanilla sound events used in wrong places, and short silences. */
@Mod.EventBusSubscriber(modid = com.example.horror.HorrorMod.MODID, value = Dist.CLIENT)
public final class Sounds {
    private static final class Queued {
        int delay;
        String name;
        Vec3 at;
        float volume;
        float pitch;
    }

    private static final List<Queued> QUEUE = new ArrayList<>();
    private static int silence;
    private static boolean own;

    private Sounds() {}

    public static void later(int delay, String name, Vec3 at, float volume, float pitch) {
        Queued q = new Queued();
        q.delay = delay;
        q.name = name;
        q.at = at;
        q.volume = volume;
        q.pitch = pitch;
        QUEUE.add(q);
    }

    public static void silence(int ticks) {
        silence = ticks;
    }

    public static void clear() {
        QUEUE.clear();
        silence = 0;
    }

    private static void play(Queued q) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        own = true;
        level.playLocalSound(q.at.x, q.at.y, q.at.z, SoundEvent.createVariableRangeEvent(new ResourceLocation(q.name)),
                SoundSource.AMBIENT, q.volume * ModConfig.AUDIO_INTENSITY.get().floatValue(), q.pitch, false);
        own = false;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        if (silence > 0) silence--;
        List<Queued> due = new ArrayList<>();
        QUEUE.removeIf(q -> {
            if (--q.delay > 0) return false;
            due.add(q);
            return true;
        });
        due.forEach(Sounds::play);
    }

    @SubscribeEvent
    public static void onSound(PlaySoundEvent event) {
        if (silence <= 0 || own || event.getSound() == null) return;
        SoundSource source = event.getSound().getSource();
        if (source != SoundSource.PLAYERS && source != SoundSource.MASTER && source != SoundSource.HOSTILE) {
            event.setSound(null);
        }
    }
}
