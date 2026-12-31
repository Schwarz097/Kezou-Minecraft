package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;

import net.minecraft.world.entity.LivingEntity;

public class ImmolationEffect {

    public static float applyUse(LivingEntity target, float damage) {

        boolean burning = target.isOnFire();

        target.igniteForSeconds(KezouConfig.value(KezouConfig.FIRE_SECONDS).floatValue());

        if (burning) {
            damage += KezouConfig.value(KezouConfig.FIRE_BONUS).floatValue();
        }

        return damage;
    }
}
