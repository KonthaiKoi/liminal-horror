package com.example.horror.command;

import com.example.horror.HorrorMod;
import com.example.horror.data.PlayerData;
import com.example.horror.dimension.Dim;
import com.example.horror.dimension.TravelManager;
import com.example.horror.entity.EntityKind;
import com.example.horror.event.Bleed;
import com.example.horror.event.Director;
import com.example.horror.event.MetaEvent;
import com.example.horror.event.Pacing;
import com.example.horror.lore.LoreManager;
import com.example.horror.net.Network;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

@Mod.EventBusSubscriber(modid = HorrorMod.MODID)
public final class HorrorCommands {
    private HorrorCommands() {}

    private static String[] names(Enum<?>[] values) {
        return Arrays.stream(values).map(v -> v.name().toLowerCase(Locale.ROOT)).toArray(String[]::new);
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("horror").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    return say(c, "day " + Pacing.day(p) + ", phase " + Pacing.phase(p)
                            + ", fragments " + LoreManager.fragments(p) + ", seals " + LoreManager.seals(p)
                            + ", corruption " + PlayerData.of(p).getInt("corruption"));
                }))
                .then(Commands.literal("day").then(Commands.argument("day", IntegerArgumentType.integer(1, 1000))
                        .executes(c -> {
                            Pacing.setDay(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "day"));
                            return say(c, "ok");
                        })))
                .then(Commands.literal("travel").then(Commands.argument("dim", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(names(Dim.values()), b))
                        .executes(c -> {
                            Dim dim = Dim.byId(StringArgumentType.getString(c, "dim"));
                            boolean ok = dim != null && TravelManager.travel(c.getSource().getPlayerOrException(), dim);
                            return say(c, ok ? "ok" : "unknown dimension");
                        })))
                .then(Commands.literal("home").executes(c -> {
                    TravelManager.home(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("spawn").then(Commands.argument("kind", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(names(EntityKind.values()), b))
                        .executes(HorrorCommands::spawn)))
                .then(Commands.literal("event").then(Commands.argument("name", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(names(MetaEvent.values()), b))
                        .executes(HorrorCommands::meta)))
                .then(Commands.literal("structure").executes(c -> say(c,
                        Bleed.appear(c.getSource().getPlayerOrException(), new Random()) ? "appeared nearby" : "no clean spot")))
                .then(Commands.literal("reset").executes(c -> {
                    PlayerData.reset(c.getSource().getPlayerOrException());
                    return say(c, "progress cleared");
                })));
    }

    private static int say(CommandContext<CommandSourceStack> c, String text) {
        c.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int spawn(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        for (EntityKind kind : EntityKind.values()) {
            if (kind.id().equals(StringArgumentType.getString(c, "kind"))) {
                return say(c, Director.spawn(player, kind) ? "spawned" : "could not spawn here");
            }
        }
        return say(c, "unknown kind");
    }

    private static int meta(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        for (MetaEvent e : MetaEvent.values()) {
            if (e.name().equalsIgnoreCase(StringArgumentType.getString(c, "name"))) {
                Network.send(player, e, new Random().nextLong());
                return 1;
            }
        }
        return say(c, "unknown event");
    }
}
