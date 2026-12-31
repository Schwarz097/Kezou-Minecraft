package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.registry.ModEffects;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDrownEvent;

@EventBusSubscriber(modid = KezouMod.MODID)
public class WaterBaneEffect extends MobEffect {

    public WaterBaneEffect() {
        super(MobEffectCategory.HARMFUL, 0x315F80);

        addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                ResourceLocation.fromNamespaceAndPath(
                        KezouMod.MODID, "water_erosion"),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                level -> -Math.min(1.0, KezouConfig.value(KezouConfig.BANE_SLOW) * (level + 1))
        );
    }

    public static void addDuration(LivingEntity target) {

        if (target.level().isClientSide()) return;

        MobEffectInstance current =
                target.getEffect(ModEffects.WATER_BANE);

        if (current != null && current.isInfiniteDuration()) return;

        int duration = current == null
                ? 0 : current.getDuration();

        duration = (int) Math.min(
                (long) duration + KezouConfig.value(KezouConfig.BANE_DURATION),
                Integer.MAX_VALUE
        );

        target.addEffect(new MobEffectInstance(
                ModEffects.WATER_BANE,
                duration, 0
        ));
    }

    @SubscribeEvent
    public static void onBreathe(LivingBreatheEvent event) {

        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide()) return;
        if (!entity.hasEffect(ModEffects.WATER_BANE)) return;

        int naturalConsumption = event.canBreathe()
                ? 0 : event.getConsumeAirAmount();

        int extraConsumption =
                entity.tickCount % 2 == 0 ? KezouConfig.value(KezouConfig.BANE_AIR_EVEN) : KezouConfig.value(KezouConfig.BANE_AIR_ODD);

        event.setCanBreathe(false);

        int air = entity.getAirSupply();

        if (air > 0) {
            event.setConsumeAirAmount(Math.min(
                    air,
                    naturalConsumption + extraConsumption
            ));
        } else {
            event.setConsumeAirAmount(1);
        }
    }

    @SubscribeEvent
    public static void onDrown(LivingDrownEvent event) {

        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide()) return;
        if (!entity.hasEffect(ModEffects.WATER_BANE)) return;

        if (entity.getAirSupply() <= -KezouConfig.value(KezouConfig.BANE_INTERVAL)) {
            event.setDrowning(true);
            event.setDamageAmount(KezouConfig.value(KezouConfig.BANE_DAMAGE).floatValue());
        }
    }
}
