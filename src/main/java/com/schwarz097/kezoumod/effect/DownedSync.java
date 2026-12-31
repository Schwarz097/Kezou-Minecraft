package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.registry.ModEffects;

import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = KezouMod.MODID)
public class DownedSync {

    private static final Map<LivingEntity, Long> STATES =
            new WeakHashMap<>();

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {

        if (!(event.getEntity() instanceof LivingEntity entity))
            return;

        if (!(entity.level() instanceof ServerLevel level))
            return;

        MobEffectInstance effect =
                entity.getEffect(ModEffects.MOUNTAIN_SEAL);

        if (effect != null) {

            long endTime = effect.isInfiniteDuration()
                    ? Long.MAX_VALUE
                    : level.getGameTime() + effect.getDuration();

            Long previous = STATES.put(entity, endTime);

            if (previous == null || previous != endTime) {

                level.getChunkSource().broadcast(
                        entity,
                        new ClientboundUpdateMobEffectPacket(
                                entity.getId(), effect, false
                        )
                );
            }

        } else if (STATES.remove(entity) != null) {

            level.getChunkSource().broadcast(
                    entity,
                    new ClientboundRemoveMobEffectPacket(
                            entity.getId(), ModEffects.MOUNTAIN_SEAL
                    )
            );
        }
    }
}
