package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.registry.ModEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

public final class DownedAnimation {
    private static final double TRANSITION_TICKS = 6.0;
    private static final Map<LivingEntity, Transition> TRANSITIONS = new WeakHashMap<>();

    private DownedAnimation() {}

    public static float progress(LivingEntity entity, float partialTick) {

        if (!entity.isAlive() || entity.isSleeping() || entity.isPassenger()
                || entity.isSwimming() || entity.isFallFlying()) {
            TRANSITIONS.remove(entity);
            return 0.0F;
        }

        boolean active = entity.hasEffect(ModEffects.MOUNTAIN_SEAL);
        double now = (double) entity.tickCount + Math.max(0.0F, Math.min(1.0F, partialTick));
        Transition t = TRANSITIONS.get(entity);
        if (t == null) {
            if (!active) return 0.0F;
            t = new Transition(0.0F, true, now);
            TRANSITIONS.put(entity, t);
        } else if (t.active() != active) {
            t = new Transition(t.sample(now), active, now);
            TRANSITIONS.put(entity, t);
        }

        float value = t.sample(now);
        if (!active && value == 0.0F) TRANSITIONS.remove(entity);
        return value;
    }

    private record Transition(float from, boolean active, double started) {
        float sample(double now) {
            float t = (float) Math.max(0.0, Math.min(1.0,
                    (now - started) / TRANSITION_TICKS));
            float eased = t * t * (3.0F - 2.0F * t);
            float target = active ? 1.0F : 0.0F;
            if (t >= 1.0F) return target;
            return from + (target - from) * eased;
        }
    }
}
