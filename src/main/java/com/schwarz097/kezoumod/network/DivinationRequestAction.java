package com.schwarz097.kezoumod.network;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.calculation.Casting;
import com.schwarz097.kezoumod.calculation.GameCalendar;
import com.schwarz097.kezoumod.calculation.RequestDirection;
import com.schwarz097.kezoumod.data.DivinationRequests;
import com.schwarz097.kezoumod.data.DivinationRequests.Request;
import com.schwarz097.kezoumod.item.CompassInventoryHandler;
import com.schwarz097.kezoumod.model.CongenitalTrigram;
import com.schwarz097.kezoumod.model.Divination;
import com.schwarz097.kezoumod.registry.ModItems;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.UUID;
import static com.schwarz097.kezoumod.network.DivinationRequestSync.Row;

public record DivinationRequestAction(int action, boolean offHand, String id,
                                     String question, int upper) implements CustomPacketPayload {
    public static final int LIST = 0, SUBMIT = 1, INBOX = 2, START = 3, CAST = 4, DECLINE = 5;
    public static final Type<DivinationRequestAction> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(KezouMod.MODID, "divination_request_action"));
    public static final StreamCodec<ByteBuf, DivinationRequestAction> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, DivinationRequestAction::action,
                    ByteBufCodecs.BOOL, DivinationRequestAction::offHand,
                    ByteBufCodecs.stringUtf8(36), DivinationRequestAction::id,
                    ByteBufCodecs.stringUtf8(160), DivinationRequestAction::question,
                    ByteBufCodecs.VAR_INT, DivinationRequestAction::upper,
                    DivinationRequestAction::new);

    @Override
    public Type<DivinationRequestAction> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, DivinationRequestAction::handle);
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("message.kezoumod.request." + key, args);
    }

    private static void error(ServerPlayer player, String scope, String reason) {
        DivinationRequestSync.send(player, scope, "error", List.of(), reason);
    }

    private static boolean canRead(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator()
                && CompassInventoryHandler.isCompass(player.getOffhandItem())
                && CompassInventoryHandler.count(player) == 1;
    }

    private static Row row(Request request, int upper, int lower, int moving) {
        return new Row(request.id().toString(), request.requesterName(), request.question(), upper, lower, moving);
    }

    private static void inbox(ServerPlayer player, DivinationRequests data) {
        DivinationRequestSync.send(player, "compass", "inbox", data.incoming(player.getUUID())
                .stream().map(r -> row(r, 0, 0, 0)).toList(), "");
    }

    private static void handle(DivinationRequestAction packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || !player.isAlive()
                    || player.isSpectator() || player.getServer() == null) return;

            DivinationRequests data = DivinationRequests.get(player.getServer());
            if (packet.action() == LIST || packet.action() == SUBMIT) {
                handlePaper(packet, player, data);
                return;
            }
            if (!canRead(player) || !packet.offHand()) {
                error(player, "compass", "no_compass");
                return;
            }
            if (packet.action() == INBOX) {
                inbox(player, data);
                return;
            }
            UUID id;
            try { id = UUID.fromString(packet.id()); }
            catch (IllegalArgumentException e) { error(player, "compass", "missing"); return; }
            Request request = data.find(id, player.getUUID());
            if (request == null) { error(player, "compass", "missing"); return; }
            ServerPlayer asker = player.getServer().getPlayerList().getPlayer(request.requester());
            if (packet.action() == DECLINE) {
                data.remove(id);
                if (asker != null) asker.sendSystemMessage(tr("declined", player.getName()));
                inbox(player, data);
                return;
            }
            if (asker == null || !asker.isAlive() || asker.isSpectator()
                    || asker.level() != player.level()) {
                error(player, "compass", "unavailable");
                return;
            }
            int lower;
            try {
                lower = RequestDirection.lower(player.getX(), player.getZ(),
                        asker.getX(), asker.getZ(), player.getYRot()).getOrder();
            } catch (IllegalArgumentException e) {
                error(player, "compass", "same_position");
                return;
            }
            long time = player.level().getGameTime();
            if (packet.action() == START || (packet.action() == CAST
                    && data.lockedLower(id, time) != lower)) {
                data.lock(id, lower, time);
                DivinationRequestSync.send(player, "compass", "started",
                        List.of(row(request, 0, lower, 0)), packet.action() == CAST ? "direction_changed" : "");
                return;
            }
            if (packet.action() != CAST || packet.upper() < 1 || packet.upper() > 8) return;
            Divination result = Casting.acquiredCastingByOrder(CongenitalTrigram.fromOrder(packet.upper()),
                    CongenitalTrigram.fromOrder(lower),
                    GameCalendar.fromDayTime(player.level().getDayTime()).hourOrder());
            data.remove(id);
            DivinationRequestSync.send(player, "compass", "result",
                    List.of(row(request, packet.upper(), lower, result.getMovingLine())), "");
            asker.displayClientMessage(tr("answered", player.getName()), true);
            asker.sendSystemMessage(tr("answer_question", player.getName(), request.question()));
            sendReading(asker, "original", result.getOriginal().getOrder(), result.getMovingLine());
            sendReading(asker, "mutual", result.getMutual().getOrder(), 0);
            sendReading(asker, "changed", result.getChanged().getOrder(), 0);
        });
    }

    private static void sendReading(ServerPlayer player, String kind, int hex, int moving) {
        String key = "gui.kezoumod.";
        String reading = key + "reading." + hex;
        player.sendSystemMessage(Component.translatable(key + kind)
                .append(" · ").append(Component.translatable(key + "hex." + hex)));
        player.sendSystemMessage(Component.translatable(reading + ".original"));
        player.sendSystemMessage(Component.translatable(reading + ".meaning"));
        if (moving > 0) {
            player.sendSystemMessage(Component.translatable(key + "moving_line", moving)
                    .append(" · ").append(Component.translatable(reading + ".line." + moving)));
            player.sendSystemMessage(Component.translatable(reading + ".line_meaning." + moving));
        }
    }

    private static void handlePaper(DivinationRequestAction packet, ServerPlayer player, DivinationRequests data) {
        ItemStack paper = player.getItemInHand(packet.offHand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!paper.is(ModItems.DIVINATION_PAPER.get())) { error(player, "paper", "no_paper"); return; }
        if (packet.action() == LIST) {
            List<Row> candidates = player.getServer().getPlayerList().getPlayers().stream()
                    .filter(p -> p != player && p.level() == player.level() && canRead(p))
                    .filter(p -> data.canSubmit(player.getUUID(), p.getUUID()))
                    .limit(128).map(p -> new Row(p.getUUID().toString(), p.getName().getString(), "", 0, 0, 0)).toList();
            DivinationRequestSync.send(player, "paper", "list", candidates, "");
            return;
        }
        UUID target;
        try { target = UUID.fromString(packet.id()); }
        catch (IllegalArgumentException e) { error(player, "paper", "unavailable"); return; }
        ServerPlayer caster = player.getServer().getPlayerList().getPlayer(target);
        String question = packet.question().strip();
        if (question.isEmpty() || question.length() > 160 || question.chars().anyMatch(Character::isISOControl)) {
            error(player, "paper", "question"); return;
        }
        if (caster == null || caster == player || caster.level() != player.level() || !canRead(caster)) {
            error(player, "paper", "unavailable"); return;
        }
        if (!data.canSubmit(player.getUUID(), target)) { error(player, "paper", "full"); return; }
        data.add(player.getUUID(), target, player.getName().getString(), question);
        if (!player.getAbilities().instabuild) {
            paper.shrink(1);
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
        }
        caster.displayClientMessage(tr("received", player.getName()), true);
        player.displayClientMessage(tr("sent", caster.getName()), true);
        DivinationRequestSync.send(player, "paper", "sent", List.of(), "");
    }
}
