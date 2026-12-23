package com.watergames.waterinventory;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(WaterInventory.ID)
public class WaterInventory {
    public static final String ID = "waterinventory";

    public WaterInventory() {
        Network.register();
        MinecraftForge.EVENT_BUS.register(ServerEvents.class);
    }
}
