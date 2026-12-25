package com.example.horror.net;

import com.example.horror.HorrorMod;
import com.example.horror.client.ClientEffects;
import com.example.horror.event.MetaEvent;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/** Server to client only. */
public final class Network {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            HorrorMod.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    /** event = -1 clears every client effect. */
    public record Effect(int event, long seed) {
        void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(event + 1);
            buf.writeLong(seed);
        }

        static Effect decode(FriendlyByteBuf buf) {
            return new Effect(buf.readVarInt() - 1, buf.readLong());
        }

        static void handle(Effect msg, Supplier<NetworkEvent.Context> context) {
            if (msg.event >= -1 && msg.event < MetaEvent.values().length) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientEffects.handle(msg.event, msg.seed));
            }
            context.get().setPacketHandled(true);
        }
    }

    public static void register() {
        CHANNEL.messageBuilder(Effect.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(Effect::encode).decoder(Effect::decode).consumerMainThread(Effect::handle).add();
    }

    public static void send(ServerPlayer player, MetaEvent event, long seed) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Effect(event.ordinal(), seed));
    }

    public static void cleanup(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Effect(-1, 0L));
    }

    private Network() {}
}
