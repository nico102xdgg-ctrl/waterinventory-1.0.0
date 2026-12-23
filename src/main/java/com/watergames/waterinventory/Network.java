package com.watergames.waterinventory;

import com.watergames.waterinventory.client.ClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class Network {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(WaterInventory.ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public record State(boolean enabled) {
    }

    public static void register() {
        CHANNEL.registerMessage(0, State.class,
                (State message, FriendlyByteBuf buffer) -> buffer.writeBoolean(message.enabled()),
                buffer -> new State(buffer.readBoolean()),
                (message, context) -> {
                    context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> ClientState.enabled = message.enabled()));
                    context.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void send(ServerPlayer player, boolean enabled) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new State(enabled));
    }
}
