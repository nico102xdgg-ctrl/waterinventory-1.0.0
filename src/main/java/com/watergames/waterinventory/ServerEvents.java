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
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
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

    @SubscribeEvent
    public static void pickup(EntityItemPickupEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isLimited(player)
                && !fits(player, event.getItem().getItem())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || !isLimited(player) || player.containerMenu != player.inventoryMenu) {
            return;
        }
        for (int i = 9; i < 36; i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            player.getInventory().items.set(i, ItemStack.EMPTY);
            moveToHotbar(player, stack);
            if (!stack.isEmpty()) {
                player.drop(stack, false);
            }
        }
    }

    private static boolean isLimited(ServerPlayer player) {
        return isEnabled(player) && !player.isCreative() && !player.isSpectator();
    }

    private static boolean fits(ServerPlayer player, ItemStack stack) {
        if (canMerge(player.getOffhandItem(), stack)) {
            return true;
        }
        for (int i = 0; i < 9; i++) {
            ItemStack slot = player.getInventory().items.get(i);
            if (slot.isEmpty() || canMerge(slot, stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean canMerge(ItemStack target, ItemStack stack) {
        return !target.isEmpty() && target.isStackable() && target.getCount() < target.getMaxStackSize()
                && ItemStack.isSameItemSameTags(target, stack);
    }

    private static void moveToHotbar(ServerPlayer player, ItemStack stack) {
        for (int i = 0; i < 9 && !stack.isEmpty(); i++) {
            ItemStack slot = player.getInventory().items.get(i);
            if (canMerge(slot, stack)) {
                int amount = Math.min(stack.getCount(), slot.getMaxStackSize() - slot.getCount());
                slot.grow(amount);
                stack.shrink(amount);
            }
        }
        for (int i = 0; i < 9 && !stack.isEmpty(); i++) {
            if (player.getInventory().items.get(i).isEmpty()) {
                player.getInventory().items.set(i, stack.copy());
                stack.setCount(0);
            }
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
