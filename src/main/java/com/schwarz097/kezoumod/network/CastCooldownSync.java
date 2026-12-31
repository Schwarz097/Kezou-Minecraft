package com.schwarz097.kezoumod.network;

import com.schwarz097.kezoumod.KezouMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CastCooldownSync(long until) implements CustomPacketPayload {
    public static final Type<CastCooldownSync> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(KezouMod.MODID, "cast_cooldown_sync"));
    public static final StreamCodec<ByteBuf, CastCooldownSync> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_LONG, CastCooldownSync::until, CastCooldownSync::new);

    private static long clientUntil;

    @Override
    public Type<CastCooldownSync> type() {
        return TYPE;
    }

    public static long clientRemainingTicks(long gameTime) {
        return Math.max(0L, clientUntil - gameTime);
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, CastCooldownSync::handle);
    }

    private static void handle(CastCooldownSync payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            clientUntil = payload.until();
        });
    }
}
