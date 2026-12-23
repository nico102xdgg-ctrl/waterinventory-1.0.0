package com.watergames.waterinventory;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collection;

public class ServerEvents {
    private static final String KEY = "waterinventoryDisabled";

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("waterinventory")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("enabled")
                        .then(Commands.argument("jugador", EntityArgument.players())
                                .executes(context -> set(context, true))))
                .then(Commands.literal("disable")
                        .then(Commands.argument("jugador", EntityArgument.players())
                                .executes(context -> set(context, false)))));
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Network.send(player, isEnabled(player));
        }
    }

    private static boolean isEnabled(ServerPlayer player) {
        return !player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(KEY);
    }

    private static int set(CommandContext<CommandSourceStack> context, boolean enabled) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "jugador");
        for (ServerPlayer player : players) {
            CompoundTag data = player.getPersistentData();
            CompoundTag saved = data.getCompound(Player.PERSISTED_NBT_TAG);
            saved.putBoolean(KEY, !enabled);
            data.put(Player.PERSISTED_NBT_TAG, saved);
            Network.send(player, enabled);
            String text = enabled ? "Inventario activado para " : "Inventario desactivado para ";
            context.getSource().sendSuccess(() -> Component.literal(text).append(player.getDisplayName()), true);
        }
        return players.size();
    }
}
