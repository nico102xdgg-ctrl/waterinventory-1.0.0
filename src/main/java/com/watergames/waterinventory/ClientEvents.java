package com.watergames.waterinventory.client;

import com.watergames.waterinventory.WaterInventory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WaterInventory.ID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void opening(ScreenEvent.Opening event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!ClientState.enabled || player == null || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (event.getNewScreen() != null && event.getNewScreen().getClass() == InventoryScreen.class) {
            event.setNewScreen(new WaterScreen(player));
        }
    }

    @SubscribeEvent
    public static void inventoryEffects(ScreenEvent.RenderInventoryMobEffects event) {
        if (hideEffects()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void hudEffects(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay().id().equals(VanillaGuiOverlay.POTION_ICONS.id()) && hideEffects()) {
            event.setCanceled(true);
        }
    }

    private static boolean hideEffects() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && !player.hasPermissions(2);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientState.enabled = true;
    }
}
