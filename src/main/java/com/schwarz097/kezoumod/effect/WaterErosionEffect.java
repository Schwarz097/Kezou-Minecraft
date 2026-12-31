package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.registry.ModEffects;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

public class WaterErosionEffect extends MobEffect {

    private static final String CURRENT_KEY =
            "kezoumod_water_current";

    public WaterErosionEffect() {

        super(MobEffectCategory.HARMFUL, 0x528D91);

        addAttributeModifier(
                Attributes.ARMOR,
                ResourceLocation.fromNamespaceAndPath(
                        KezouMod.MODID, "sunder"),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                level -> -Math.min(1.0, KezouConfig.value(KezouConfig.EROSION_ARMOR) * (level + 1))
        );
    }

    public static void applyUse(
            LivingEntity target, Vec3 sourcePosition) {

        if (target.level().isClientSide()) return;

        MobEffectInstance current =
                target.getEffect(ModEffects.WATER_EROSION);

        int amplifier = current == null
                ? 0
                : Math.min(current.getAmplifier() + 1,
                KezouConfig.value(KezouConfig.EROSION_STACKS) - 1);

        target.addEffect(new MobEffectInstance(
                ModEffects.WATER_EROSION,
                KezouConfig.value(KezouConfig.EROSION_DURATION),
                amplifier
        ));

        CompoundTag data = new CompoundTag();

        data.putDouble("x", sourcePosition.x);
        data.putDouble("z", sourcePosition.z);

        data.putLong("until",
                target.level().getGameTime() + KezouConfig.value(KezouConfig.EROSION_CURRENT_TICKS));

        target.getPersistentData().put(CURRENT_KEY, data);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(
            int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(
            LivingEntity entity, int amplifier) {

        if (entity.level().isClientSide()) return true;

        CompoundTag persistent = entity.getPersistentData();

        if (!persistent.contains(CURRENT_KEY)) return true;

        CompoundTag data = persistent.getCompound(CURRENT_KEY);

        if (entity.level().getGameTime()
                >= data.getLong("until")) {

            persistent.remove(CURRENT_KEY);
            return true;
        }

        double x = data.getDouble("x") - entity.getX();
        double z = data.getDouble("z") - entity.getZ();

        double distance = Math.sqrt(x * x + z * z);
        if (distance <= KezouConfig.value(KezouConfig.EROSION_STOP)) return true;

        Vec3 direction = new Vec3(x / distance, 0, z / distance);

        Vec3 velocity = entity.getDeltaMovement();

        double speed = Math.min(
                KezouConfig.value(KezouConfig.EROSION_SPEED),
                distance - KezouConfig.value(KezouConfig.EROSION_STOP)
        );

        double correction = speed - velocity.dot(direction);

        entity.setDeltaMovement(
                velocity.add(direction.scale(correction))
        );

        entity.hasImpulse = true;
        entity.hurtMarked = true;

        return true;
    }
}
