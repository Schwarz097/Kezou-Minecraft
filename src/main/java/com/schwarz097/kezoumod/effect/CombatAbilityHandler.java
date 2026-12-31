package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.config.KezouConfig;
import com.schwarz097.kezoumod.data.CompassState;
import com.schwarz097.kezoumod.registry.ModDataComponents;
import net.minecraft.world.item.ItemStack;
import com.schwarz097.kezoumod.model.Divination;
import com.schwarz097.kezoumod.model.CongenitalTrigram;
import com.schwarz097.kezoumod.registry.ModEffects;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = KezouMod.MODID)
public final class CombatAbilityHandler {
    private CombatAbilityHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack compass = ActiveAbilityHandler.getActiveCompass(player);
        CompassState state = compass.isEmpty() ? null : compass.get(ModDataComponents.COMPASS_STATE.get());
        Divination divination = state == null ? null : state.toDivination();
        int remaining = ActiveAbilityHandler.remainingEffectTicks(player, compass);
        CongenitalTrigram body = divination == null ? null : divination.getBody();
        CongenitalTrigram use = divination == null ? null : divination.getUse();
        for (CongenitalTrigram trigram : CongenitalTrigram.values()) {
            updateMarker(player, ModEffects.body(trigram), body == trigram, remaining);
            updateMarker(player, ModEffects.use(trigram), use == trigram, remaining);
        }
        if (body == null) return;
        switch (body) {
            case DUI -> {
                if (player.tickCount % KezouConfig.value(KezouConfig.HEAL_INTERVAL) == 0) {
                    player.heal(KezouConfig.value(KezouConfig.HEAL_AMOUNT).floatValue());
                }
            }
            case LI -> nativeEffect(player, MobEffects.FIRE_RESISTANCE,
                    KezouConfig.value(KezouConfig.LI_FIRE_RESISTANCE), remaining);
            case KAN -> {
                nativeEffect(player, MobEffects.WATER_BREATHING,
                        KezouConfig.value(KezouConfig.KAN_BREATHING), remaining);
                nativeEffect(player, MobEffects.CONDUIT_POWER,
                        KezouConfig.value(KezouConfig.KAN_CONDUIT), remaining);
                nativeEffect(player, MobEffects.DOLPHINS_GRACE,
                        KezouConfig.value(KezouConfig.KAN_DOLPHIN), remaining);
            }
            case GEN -> nativeEffect(player, MobEffects.DAMAGE_RESISTANCE,
                    KezouConfig.value(KezouConfig.GEN_RESISTANCE), remaining);
            default -> {}
        }
    }

    private static void updateMarker(ServerPlayer player, Holder<MobEffect> effect, boolean active, int remaining) {
        if (active) {
            MobEffectInstance existing = player.getEffect(effect);
            if (existing != null && existing.isInfiniteDuration() != (remaining == -1)) {
                player.removeEffect(effect);
                existing = null;
            }
            if (existing == null) {
                player.addEffect(new MobEffectInstance(effect, remaining, 0, false, false, true));
            } else if (remaining > 0 && Math.abs(existing.getDuration() - remaining) > 2) {
                player.removeEffect(effect);
                player.addEffect(new MobEffectInstance(effect, remaining, 0, false, false, true));
            }
        } else if (player.hasEffect(effect)) {
            player.removeEffect(effect);
        }
    }

    private static void nativeEffect(ServerPlayer player, Holder<MobEffect> effect, int level, int remaining) {
        int duration = KezouConfig.value(KezouConfig.PASSIVE_REFRESH);
        if (remaining > 0) duration = Math.min(duration, remaining);
        MobEffectInstance existing = player.getEffect(effect);
        int amplifier = level - 1;
        if (existing != null && (existing.isInfiniteDuration()
                || existing.getAmplifier() > amplifier
                || (existing.getAmplifier() == amplifier && existing.getDuration() > duration / 2))) {
            return;
        }
        player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false, false));
    }

    @SubscribeEvent
    public static void onDamagePre(LivingDamageEvent.Pre event) {
        if (event.getNewDamage() <= 0 || event.getEntity().level().isClientSide()) return;
        if (event.getSource().is(WindSlashEffect.DAMAGE_TYPE)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
        if (attacker == event.getEntity()) return;
        Divination d = ActiveAbilityHandler.getActiveDivination(attacker);
        if (d != null && d.getUse() == CongenitalTrigram.LI) {
            event.setNewDamage(ImmolationEffect.applyUse(event.getEntity(), event.getNewDamage()));
        }
    }

    @SubscribeEvent
    public static void onDamagePost(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || event.getNewDamage() <= 0) return;
        if (event.getSource().is(WindSlashEffect.DAMAGE_TYPE)) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == target) return;
        if (target instanceof ServerPlayer defender) {
            Divination d = ActiveAbilityHandler.getActiveDivination(defender);
            if (d != null && d.getBody() == CongenitalTrigram.ZHEN && attacker.isAlive()) {
                TribulationEffect.addStack(attacker);
            }
        }
        if (!(attacker instanceof ServerPlayer player) || !target.isAlive()) return;
        Divination d = ActiveAbilityHandler.getActiveDivination(player);
        if (d == null) return;
        switch (d.getUse()) {
            case ZHEN -> TribulationEffect.addStack(target);
            case XUN -> WindSlashEffect.applyUse(player, target);
            case KAN -> WaterBaneEffect.addDuration(target);
            case DUI -> WaterErosionEffect.applyUse(target, player.position());
            case GEN -> MountainSealEffect.applyUse(target);
            default -> {}
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof ServerPlayer player)) return;
        Divination d = ActiveAbilityHandler.getActiveDivination(player);
        if (d != null && d.getBody() == CongenitalTrigram.XUN
                && WindWallEffect.reflect(event.getProjectile(), player, hit.getLocation())) {
            event.setCanceled(true);
        }
    }
}
