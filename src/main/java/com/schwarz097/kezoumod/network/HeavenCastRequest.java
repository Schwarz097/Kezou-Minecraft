package com.schwarz097.kezoumod.network;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.data.CompassState;
import com.schwarz097.kezoumod.item.CompassInventoryHandler;
import com.schwarz097.kezoumod.registry.ModDataComponents;
import com.schwarz097.kezoumod.registry.ModItems;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record HeavenCastRequest(boolean offHand, int upper, int lower, int movingLine)
        implements CustomPacketPayload {
    public static final Type<HeavenCastRequest> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(KezouMod.MODID, "heaven_cast_request"));

    public static final StreamCodec<ByteBuf, HeavenCastRequest> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, HeavenCastRequest::offHand,
            ByteBufCodecs.VAR_INT, HeavenCastRequest::upper,
            ByteBufCodecs.VAR_INT, HeavenCastRequest::lower,
            ByteBufCodecs.VAR_INT, HeavenCastRequest::movingLine,
            HeavenCastRequest::new
    );

    @Override
    public Type<HeavenCastRequest> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, HeavenCastRequest::handle);
    }

    private static void handle(HeavenCastRequest request, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)
                    || !player.isAlive() || player.isSpectator()) return;

            if (request.upper() < 1 || request.upper() > 8
                    || request.lower() < 1 || request.lower() > 8
                    || request.movingLine() < 1 || request.movingLine() > 6) return;

            if (request.offHand() || CompassInventoryHandler.count(player) != 1) return;
            ItemStack stack = player.getMainHandItem();
            if (!stack.is(ModItems.HEAVEN_COMPASS.get())) return;

            stack.set(ModDataComponents.COMPASS_STATE.get(), new CompassState(
                    request.upper(), request.lower(), request.movingLine(),
                    player.level().getDayTime(), player.level().getGameTime()));
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
        });
    }
}
