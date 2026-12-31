package com.schwarz097.kezoumod.network;

import com.google.gson.Gson;
import com.schwarz097.kezoumod.KezouMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;

public record DivinationRequestSync(String scope, String content) implements CustomPacketPayload {
    public static final Type<DivinationRequestSync> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(KezouMod.MODID, "divination_request_sync"));
    public static final StreamCodec<ByteBuf, DivinationRequestSync> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.stringUtf8(16), DivinationRequestSync::scope,
                    ByteBufCodecs.stringUtf8(32767), DivinationRequestSync::content, DivinationRequestSync::new);

    public record Row(String id, String player, String question, int upper, int lower, int moving) {}
    public record Snapshot(String kind, List<Row> rows, String notice) {}
    private static final Gson GSON = new Gson();
    private static Snapshot paper, compass;
    private static long paperVersion, compassVersion;

    @Override
    public Type<DivinationRequestSync> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, (payload, context) ->
                context.enqueueWork(() -> {
                    Snapshot snapshot = GSON.fromJson(payload.content(), Snapshot.class);
                    if ("paper".equals(payload.scope())) {
                        paper = snapshot;
                        paperVersion++;
                    } else if ("compass".equals(payload.scope())) {
                        compass = snapshot;
                        compassVersion++;
                    }
                }));
    }

    public static void send(ServerPlayer player, String scope, String kind, List<Row> rows, String notice) {
        PayloadSync.send(player,
                new DivinationRequestSync(scope, GSON.toJson(new Snapshot(kind, rows, notice))));
    }

    public static Snapshot paper() { return paper; }
    public static Snapshot compass() { return compass; }
    public static long paperVersion() { return paperVersion; }
    public static long compassVersion() { return compassVersion; }
}
