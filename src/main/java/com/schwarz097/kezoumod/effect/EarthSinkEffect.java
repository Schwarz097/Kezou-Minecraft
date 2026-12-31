package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;

import com.schwarz097.kezoumod.registry.ModEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EarthSinkEffect extends MobEffect {

    public static Vec3 movementMultiplier() {
        return new Vec3(KezouConfig.value(KezouConfig.EARTH_SLOW), 1.0, KezouConfig.value(KezouConfig.EARTH_SLOW));
    }

    public EarthSinkEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x806044);
    }

    public static void applyUse(LivingEntity caster) {

        if (caster.level().isClientSide()) return;

        if (isCaster(caster)) return;

        caster.addEffect(new MobEffectInstance(
                ModEffects.EARTH_SINK,
                KezouConfig.value(KezouConfig.EARTH_DURATION),
                0, false, true, false
        ));
    }

    public static boolean cancelUse(LivingEntity caster) {
        if (caster.level().isClientSide() || !isCaster(caster)) return false;
        caster.removeEffect(ModEffects.EARTH_SINK);
        return true;
    }

    public static boolean isCaster(LivingEntity entity) {
        return entity.hasEffect(ModEffects.EARTH_SINK);
    }

    public static boolean isEarthWalker(LivingEntity entity) {
        return entity instanceof Player && entity.hasEffect(ModEffects.KUN_BODY);
    }

    public static boolean isAffectedBlock(LivingEntity entity, BlockPos pos) {
        Level level = entity.level();
        return (isEarthWalker(entity) || inField(level, pos))
                && level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }

    public static boolean inField(Level level, BlockPos pos) {

        Vec3 center = Vec3.atCenterOf(pos);

        for (Player player : level.players()) {

            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }

            if (isCaster(player)
                    && player.distanceToSqr(center)
                    <= KezouConfig.value(KezouConfig.EARTH_RADIUS) * KezouConfig.value(KezouConfig.EARTH_RADIUS)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isSoftBlock(Level level, BlockPos pos) {

        return inField(level, pos)
                && level.getBlockState(pos)
                .isCollisionShapeFullBlock(level, pos);
    }

    public static boolean isInside(LivingEntity entity) {

        BlockPos feet = BlockPos.containing(
                entity.getX(),
                entity.getY() + 0.25,
                entity.getZ()
        );

        return isAffectedBlock(entity, feet)
                || isHeadInside(entity);
    }

    public static boolean isHeadInside(LivingEntity entity) {

        BlockPos head = BlockPos.containing(
                entity.getX(),
                entity.getEyeY(),
                entity.getZ()
        );

        return isAffectedBlock(entity, head);
    }
}
