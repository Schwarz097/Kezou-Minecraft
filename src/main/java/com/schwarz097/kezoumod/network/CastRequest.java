package com.schwarz097.kezoumod.network;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.calculation.Casting;
import com.schwarz097.kezoumod.calculation.GameCalendar;
import com.schwarz097.kezoumod.data.CompassState;
import com.schwarz097.kezoumod.data.PlayerCastCooldown;
import com.schwarz097.kezoumod.item.CompassInventoryHandler;
import net.minecraft.network.chat.Component;
import com.schwarz097.kezoumod.model.Divination;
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

public record CastRequest(boolean offHand) implements CustomPacketPayload {
    public static final Type<CastRequest> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(KezouMod.MODID, "cast_request"));

    public static final StreamCodec<ByteBuf, CastRequest> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, CastRequest::offHand, CastRequest::new);

    @Override
    public Type<CastRequest> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, CastRequest::handle);
    }

    private static void handle(CastRequest request, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)
                    || !player.isAlive() || player.isSpectator()) return;
            if (request.offHand() || CompassInventoryHandler.count(player) != 1) return;
            ItemStack stack = player.getMainHandItem();
            if (!stack.is(ModItems.DIVINATION_COMPASS.get())) return;

            if (PlayerCastCooldown.remainingTicks(player) > 0) {
                PlayerCastCooldown.sync(player);
                player.displayClientMessage(Component.translatable("message.kezoumod.casting_cooldown"), true);
                return;
            }

            long gameTime = player.level().getGameTime();
            long dayTime = player.level().getDayTime();
            GameCalendar time = GameCalendar.fromDayTime(dayTime);
            Divination result = Casting.congenitalCastingByOrder(
                    time.yearOrder(), time.month(), time.day(), time.hourOrder());

            stack.set(ModDataComponents.COMPASS_STATE.get(),
                    CompassState.fromDivination(result, dayTime, gameTime));
            PlayerCastCooldown.start(player);
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
        });
    }
}
