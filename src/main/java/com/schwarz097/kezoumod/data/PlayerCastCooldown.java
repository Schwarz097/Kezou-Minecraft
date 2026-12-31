package com.schwarz097.kezoumod.data;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.config.KezouConfig;
import com.schwarz097.kezoumod.network.CastCooldownSync;
import com.schwarz097.kezoumod.network.PayloadSync;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = KezouMod.MODID)
public final class PlayerCastCooldown {
    private static final String KEY = "kezoumod_cast_cooldown_until";

    private PlayerCastCooldown() {}

    public static long until(ServerPlayer player) {
        return player.getPersistentData().getLong(KEY);
    }

    public static long remainingTicks(ServerPlayer player) {
        return Math.max(0L, until(player) - player.level().getGameTime());
    }

    public static void start(ServerPlayer player) {
        long duration = 20L * KezouConfig.value(KezouConfig.CAST_COOLDOWN_SECONDS);
        player.getPersistentData().putLong(KEY, player.level().getGameTime() + duration);
        sync(player);
    }

    public static void sync(ServerPlayer player) {
        PayloadSync.send(player, new CastCooldownSync(until(player)));
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getPersistentData().putLong(KEY, event.getOriginal().getPersistentData().getLong(KEY));
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
}
