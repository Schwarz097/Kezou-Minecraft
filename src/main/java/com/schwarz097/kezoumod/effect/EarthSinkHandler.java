package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.registry.ModEffects;

import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import java.util.Map;
import java.util.WeakHashMap;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = KezouMod.MODID)
public class EarthSinkHandler {

    private static final String SYNC_KEY =
            "kezoumod_earth_sink_synced";

    private static final int SYNC_INTERVAL = 20;
    private static final Map<LivingEntity, Long> LAST_UNDERGROUND = new WeakHashMap<>();

    private static boolean canEarthWalk(LivingEntity entity) {
        return EarthSinkEffect.isEarthWalker(entity) || EarthSinkEffect.isCaster(entity);
    }

    private static void clearUndergroundFall(LivingEntity entity) {
        if (!canEarthWalk(entity)) {
            if (!entity.level().isClientSide()) LAST_UNDERGROUND.remove(entity);
            return;
        }
        if (EarthSinkEffect.isInside(entity)) {
            entity.fallDistance = 0;
            if (!entity.level().isClientSide()) {
                LAST_UNDERGROUND.put(entity, entity.level().getGameTime());
            }
        }
    }

    private static boolean undergroundFall(LivingEntity entity) {
        if (!canEarthWalk(entity)) return false;
        if (EarthSinkEffect.isInside(entity)) return true;
        Long last = LAST_UNDERGROUND.get(entity);
        if (last == null) return false;
        long elapsed = entity.level().getGameTime() - last;
        return elapsed >= 0 && elapsed <= 1;
    }

    @SubscribeEvent
    public static void onBeforeTick(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity entity) {
            clearUndergroundFall(entity);
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (undergroundFall(entity)) {
            entity.fallDistance = 0;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {

        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        if (event.getSource().is(DamageTypes.FALL) && undergroundFall(entity)) {
            entity.fallDistance = 0;
            event.setCanceled(true);
            return;
        }

        if (!event.getSource().is(DamageTypes.IN_WALL)) {
            return;
        }

        if (EarthSinkEffect.isCaster(entity) || EarthSinkEffect.isEarthWalker(entity)) {

            event.setCanceled(true);
            return;
        }

        if (EarthSinkEffect.isHeadInside(entity)) {

            event.setAmount(
                    KezouConfig.value(KezouConfig.EARTH_DAMAGE).floatValue()
            );
        }
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {

        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }

        clearUndergroundFall(entity);
        if (entity.level().isClientSide()) return;

        if (entity instanceof ServerPlayer player) {
            syncEffect(player);
        }

        if (!entity.isAlive() || entity.isSpectator()) return;

        if (EarthSinkEffect.isCaster(entity) || EarthSinkEffect.isEarthWalker(entity)) return;

        if (entity.tickCount % KezouConfig.value(KezouConfig.EARTH_INTERVAL) != 0) {
            return;
        }

        if (!EarthSinkEffect.isHeadInside(entity)) return;

        if (!entity.isInWall()) {

            entity.hurt(
                    entity.damageSources().inWall(),
                    KezouConfig.value(KezouConfig.EARTH_DAMAGE).floatValue()
            );
        }
    }

    private static void syncEffect(ServerPlayer player) {

        boolean previouslyActive =
                player.getPersistentData().getBoolean(SYNC_KEY);

        MobEffectInstance effect =
                player.getEffect(ModEffects.EARTH_SINK);

        if (effect != null) {

            if (!previouslyActive
                    || player.tickCount % SYNC_INTERVAL == 0) {

                player.serverLevel().getChunkSource().broadcast(
                        player,
                        new ClientboundUpdateMobEffectPacket(
                                player.getId(),
                                effect,
                                false
                        )
                );

                player.getPersistentData().putBoolean(
                        SYNC_KEY, true
                );
            }

        } else if (previouslyActive) {

            player.serverLevel().getChunkSource().broadcast(
                    player,
                    new ClientboundRemoveMobEffectPacket(
                            player.getId(),
                            ModEffects.EARTH_SINK
                    )
            );

            player.getPersistentData().remove(SYNC_KEY);
        }
    }
}
