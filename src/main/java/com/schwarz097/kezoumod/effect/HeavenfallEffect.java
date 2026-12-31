package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.registry.ModEffects;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;

import java.util.UUID;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = KezouMod.MODID)
public class HeavenfallEffect extends MobEffect {

    private static final String SLAM_KEY =
            "kezoumod_heavenfall_until";

    private static final String CAST_KEY = "kezoumod_heavenfall_cast";
    private static final String CAST_UNTIL_KEY = "kezoumod_heavenfall_cast_until";
    private static final String OWNER_KEY = "kezoumod_heavenfall_owner";
    private static final String TOKEN_KEY = "kezoumod_heavenfall_token";

    private static boolean hasToken(LivingEntity entity, UUID token) {
        CompoundTag data = entity.getPersistentData();
        return data.hasUUID(TOKEN_KEY) && data.getUUID(TOKEN_KEY).equals(token);
    }

    private static void markTarget(LivingEntity entity, ServerPlayer caster, UUID token) {
        CompoundTag data = entity.getPersistentData();
        data.putUUID(OWNER_KEY, caster.getUUID());
        data.putUUID(TOKEN_KEY, token);
    }

    private static void clearTarget(LivingEntity entity) {
        CompoundTag data = entity.getPersistentData();
        data.remove(OWNER_KEY);
        data.remove(TOKEN_KEY);
    }

    public static boolean cancelUse(ServerPlayer caster) {
        CompoundTag data = caster.getPersistentData();
        if (!data.hasUUID(CAST_KEY)
                || data.getLong(CAST_UNTIL_KEY) <= caster.level().getGameTime()) return false;

        UUID token = data.getUUID(CAST_KEY);
        data.remove(CAST_KEY);
        data.remove(CAST_UNTIL_KEY);

        if (hasToken(caster, token)) {
            clearTarget(caster);
            data.remove(SLAM_KEY);
            caster.removeEffect(ModEffects.HEAVENFALL);
        }
        return true;
    }

    private static boolean castValid(LivingEntity entity, ServerLevel level) {
        CompoundTag data = entity.getPersistentData();
        if (!data.hasUUID(TOKEN_KEY) || !data.hasUUID(OWNER_KEY)) return true;
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(data.getUUID(OWNER_KEY));
        if (owner == null || !owner.isAlive()) return false;
        CompoundTag ownerData = owner.getPersistentData();
        return ownerData.hasUUID(CAST_KEY)
                && ownerData.getUUID(CAST_KEY).equals(data.getUUID(TOKEN_KEY));
    }

    private static void clearCancelledEffect(LivingEntity entity, ServerLevel level) {
        if (!entity.hasEffect(ModEffects.HEAVENFALL)) {
            clearTarget(entity);
            return;
        }
        if (castValid(entity, level)) return;
        clearTarget(entity);
        entity.getPersistentData().remove(SLAM_KEY);
        entity.removeEffect(ModEffects.HEAVENFALL);
    }

    @SubscribeEvent
    public static void onBeforeTick(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity entity
                && entity.level() instanceof ServerLevel level
                && entity.getPersistentData().hasUUID(TOKEN_KEY)) {
            clearCancelledEffect(entity, level);
        }
    }

    private static int duration() {
        return KezouConfig.value(KezouConfig.HEAVEN_LIFT_TICKS) + KezouConfig.value(KezouConfig.HEAVEN_HOVER_TICKS) + 1;
    }

    public HeavenfallEffect() {

        super(MobEffectCategory.HARMFUL, 0xD6C38A);

        addAttributeModifier(
                Attributes.GRAVITY,
                ResourceLocation.fromNamespaceAndPath(
                        KezouMod.MODID, "heavenfall"),
                -1.0,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    public static void applyUse(ServerPlayer caster) {

        clearCancelledEffect(caster, caster.serverLevel());
        if (caster.hasEffect(ModEffects.HEAVENFALL)) return;

        long time = caster.level().getGameTime();
        int duration = duration();
        UUID token = UUID.randomUUID();

        if (!caster.addEffect(new MobEffectInstance(
                ModEffects.HEAVENFALL, duration, 0, false, true, false))) return;
        caster.getPersistentData().remove(SLAM_KEY);
        caster.getPersistentData().putUUID(CAST_KEY, token);
        caster.getPersistentData().putLong(CAST_UNTIL_KEY, time + duration);
        markTarget(caster, caster, token);

        for (LivingEntity target :
                caster.level().getEntitiesOfClass(
                        LivingEntity.class,
                        caster.getBoundingBox().inflate(KezouConfig.value(KezouConfig.HEAVEN_RADIUS)),
                        entity -> entity.isAlive()
                                && entity != caster
                                && !entity.isSpectator()
                                && !caster.isAlliedTo(entity)
                                && entity.distanceToSqr(caster)
                                <= KezouConfig.value(KezouConfig.HEAVEN_RADIUS) * KezouConfig.value(KezouConfig.HEAVEN_RADIUS)
                )) {

            clearCancelledEffect(target, caster.serverLevel());
            if (target.hasEffect(ModEffects.HEAVENFALL)) {
                continue;
            }

            if (target.getPersistentData().getLong(SLAM_KEY)
                    > time) {
                continue;
            }

            if (target.addEffect(new MobEffectInstance(
                    ModEffects.HEAVENFALL, duration, 0))) {
                markTarget(target, caster, token);
            }
        }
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

        MobEffectInstance effect =
                entity.getEffect(ModEffects.HEAVENFALL);

        if (effect == null) return true;

        int remaining = effect.getDuration();

        entity.fallDistance = 0;

        Vec3 motion = entity.getDeltaMovement();
        double verticalSpeed;

        if (remaining > KezouConfig.value(KezouConfig.HEAVEN_HOVER_TICKS) + 1) {

            verticalSpeed = KezouConfig.value(KezouConfig.HEAVEN_LIFT_SPEED);

        } else if (remaining > 1) {

            verticalSpeed = 0;

        } else {

            verticalSpeed = KezouConfig.value(KezouConfig.HEAVEN_SLAM_SPEED);
            clearTarget(entity);

            entity.getPersistentData().putLong(
                    SLAM_KEY,
                    entity.level().getGameTime() + KezouConfig.value(KezouConfig.HEAVEN_SLAM_WINDOW)
            );
        }

        entity.setDeltaMovement(
                motion.x, verticalSpeed, motion.z);

        entity.hurtMarked = true;

        return true;
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {

        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide()) return;

        if (entity.hasEffect(ModEffects.QIAN_BODY) || entity.hasEffect(ModEffects.QIAN_USE)) {
            event.setCanceled(true);
            entity.getPersistentData().remove(SLAM_KEY);
            return;
        }

        if (entity.getPersistentData().getLong(SLAM_KEY)
                <= entity.level().getGameTime()) return;

        event.setDamageMultiplier(
                event.getDamageMultiplier() * KezouConfig.value(KezouConfig.HEAVEN_FALL_MULTIPLIER).floatValue()
        );

        entity.getPersistentData().remove(SLAM_KEY);
    }
}
