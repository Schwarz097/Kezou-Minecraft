package com.schwarz097.kezoumod.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class PayloadSync {
    private PayloadSync() {}

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        var listener = player.connection;
        if (listener == null) return;

        var connection = listener.getConnection();
        if (connection == null || connection.channel() == null
                || !connection.isConnected() || !listener.hasChannel(payload)) return;

        PacketDistributor.sendToPlayer(player, payload);
    }
}
