package com.schwarz097.kezoumod.network;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.calculation.RequestDirection;
import com.schwarz097.kezoumod.data.DivinationRequests;
import com.schwarz097.kezoumod.item.CompassInventoryHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = KezouMod.MODID)
public record RequestNeedleSync(float bearing) implements CustomPacketPayload {
    public static final Type<RequestNeedleSync> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(KezouMod.MODID, "request_needle_sync"));
    public static final StreamCodec<ByteBuf,RequestNeedleSync> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.FLOAT, RequestNeedleSync::bearing, RequestNeedleSync::new);

    private static float clientBearing;
    private static long receivedAt;

    @Override
    public Type<RequestNeedleSync> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, (payload, context) ->
                context.enqueueWork(() -> {
                    clientBearing = payload.bearing();
                    receivedAt = System.nanoTime();
                }));
    }

    public static float clientBearing() {
        return System.nanoTime()-receivedAt < 1_500_000_000L ? clientBearing : 0;
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
                || player.isSpectator() || player.getServer() == null
                || player.tickCount % 10 != 0
                || !CompassInventoryHandler.isCompass(player.getOffhandItem())
                || CompassInventoryHandler.count(player) != 1) return;

        float bearing = 0;
        var requests = DivinationRequests.get(player.getServer());
        for (var request : requests.needleOrder(player.getUUID(), player.level().getGameTime())) {
            ServerPlayer asker = player.getServer().getPlayerList().getPlayer(request.requester());
            if (asker == null || !asker.isAlive() || asker.isSpectator() || asker.level() != player.level()) continue;
            try {
                bearing = (float)RequestDirection.absoluteAzimuth(player.getX(), player.getZ(), asker.getX(), asker.getZ());
                break;
            } catch (IllegalArgumentException ignored) {}
        }
        PayloadSync.send(player, new RequestNeedleSync(bearing));
    }
}
