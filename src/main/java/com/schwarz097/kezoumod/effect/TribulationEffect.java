package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.registry.ModEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.*;

@EventBusSubscriber(modid = KezouMod.MODID)
public class TribulationEffect extends MobEffect {

    private static final Map<LivingEntity, Integer> PENDING =
            new WeakHashMap<>();

    private record Flash(Vec3 position, long time) {}

    private static final class Strike {
        final UUID target;
        final float bonusDamage;
        final float normalDamage;
        boolean applied;
        boolean positioned;

        Strike(UUID target, float bonusDamage, float normalDamage) {
            this.target = target;
            this.bonusDamage = bonusDamage;
            this.normalDamage = normalDamage;
        }
    }

    private static final Map<LightningBolt, Strike> REAL_STRIKES = new WeakHashMap<>();

    private static final Map<ServerLevel, List<Flash>> FLASHES =
            new WeakHashMap<>();

    public TribulationEffect() {
        super(MobEffectCategory.HARMFUL, 0xB6A8EF);
    }

    public static void addStack(LivingEntity target) {

        if (target.level().isClientSide()) return;

        MobEffectInstance current =
                target.getEffect(ModEffects.TRIBULATION);

        int stacks = current == null
                ? 0
                : current.getAmplifier() + 1;

        if (stacks >= KezouConfig.value(KezouConfig.THUNDER_STACKS)) return;

        target.addEffect(new MobEffectInstance(
                ModEffects.TRIBULATION,
                KezouConfig.value(KezouConfig.THUNDER_DELAY),
                stacks
        ));
    }

    @SubscribeEvent
    public static void onExpired(MobEffectEvent.Expired event) {

        MobEffectInstance effect = event.getEffectInstance();

        if (effect == null) return;

        if (effect.getEffect().value()
                != ModEffects.TRIBULATION.get()) return;

        LivingEntity target = event.getEntity();

        if (target.level().isClientSide()) return;

        int stacks = Math.min(
                KezouConfig.value(KezouConfig.THUNDER_STACKS),
                effect.getAmplifier() + 1
        );

        PENDING.put(target, stacks);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {

        if (!(event.getEntity() instanceof LivingEntity target))
            return;

        if (!(target.level() instanceof ServerLevel level))
            return;

        Integer stacks = PENDING.remove(target);

        if (stacks == null || !target.isAlive()) return;

        if (target.hasEffect(ModEffects.TRIBULATION)) return;

        List<Flash> flashes = FLASHES.computeIfAbsent(
                level, key -> new ArrayList<>()
        );

        for (int i = 1; i < stacks; i++) {

            double angle = 2 * Math.PI * i / stacks;
            double radius = 0.65;

            Vec3 position = target.position().add(
                    Math.cos(angle) * radius,
                    0,
                    Math.sin(angle) * radius
            );

            flashes.add(new Flash(
                    position,
                    level.getGameTime()
                            + (long) i * KezouConfig.value(KezouConfig.THUNDER_FLASH_INTERVAL)
            ));
        }

        float damage = 0.0F;

        for (int i = 0; i < stacks; i++) {

            damage += (float) (
                    KezouConfig.value(KezouConfig.THUNDER_BASE_DAMAGE).floatValue() * Math.pow(
                            KezouConfig.value(KezouConfig.THUNDER_MAX_MULTIPLIER),
                            i / Math.max(1.0, KezouConfig.value(KezouConfig.THUNDER_STACKS) - 1.0)
                    )
            );
        }

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
        if (lightning != null) {
            lightning.moveTo(target.position());
            lightning.setVisualOnly(false);
            REAL_STRIKES.put(lightning, new Strike(target.getUUID(), damage, lightning.getDamage()));
            if (!level.addFreshEntity(lightning)) REAL_STRIKES.remove(lightning);
        }
    }

    @SubscribeEvent
    public static void onLightningTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LightningBolt lightning)
                || !(lightning.level() instanceof ServerLevel level)) return;
        Strike strike = REAL_STRIKES.get(lightning);
        if (strike == null || strike.positioned) return;
        strike.positioned = true;
        Entity target = level.getEntity(strike.target);
        if (target != null && target.isAlive()) lightning.moveTo(target.position());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onStrike(EntityStruckByLightningEvent event) {
        LightningBolt lightning = event.getLightning();
        Strike strike = REAL_STRIKES.get(lightning);
        if (strike == null) return;

        if (!strike.applied && event.getEntity().getUUID().equals(strike.target)) {
            lightning.setDamage(strike.normalDamage + strike.bonusDamage);
            strike.applied = true;
        } else {
            lightning.setDamage(strike.normalDamage);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {

        if (!(event.getLevel() instanceof ServerLevel level))
            return;

        List<Flash> flashes = FLASHES.get(level);

        if (flashes == null) return;

        Iterator<Flash> iterator = flashes.iterator();

        while (iterator.hasNext()) {

            Flash flash = iterator.next();

            if (level.getGameTime() < flash.time())
                continue;

            LightningBolt lightning =
                    EntityType.LIGHTNING_BOLT.create(level);

            if (lightning != null) {

                lightning.moveTo(flash.position());
                lightning.setVisualOnly(true);

                level.addFreshEntity(lightning);
            }

            iterator.remove();
        }

        if (flashes.isEmpty()) {
            FLASHES.remove(level);
        }
    }
}
