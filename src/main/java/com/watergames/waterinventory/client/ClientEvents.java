package com.watergames.waterinventory.client;

import com.watergames.waterinventory.WaterInventory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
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
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientState.enabled = true;
    }
}
