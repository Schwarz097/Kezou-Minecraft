package com.schwarz097.kezoumod.network;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.effect.ActiveAbilityHandler;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ActivateAbilityRequest()
        implements CustomPacketPayload {

    public static final Type<ActivateAbilityRequest> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    KezouMod.MODID, "activate_ability"));

    public static final StreamCodec<ByteBuf, ActivateAbilityRequest>
            STREAM_CODEC =
            StreamCodec.unit(new ActivateAbilityRequest());

    @Override
    public Type<ActivateAbilityRequest> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {

        event.registrar("1").playToServer(
                TYPE,
                STREAM_CODEC,
                ActivateAbilityRequest::handle
        );
    }

    private static void handle(
            ActivateAbilityRequest request,
            IPayloadContext context) {

        if (context.player() instanceof ServerPlayer player) {
            ActiveAbilityHandler.activate(player);
        }
    }
}
