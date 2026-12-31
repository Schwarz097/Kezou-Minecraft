package com.schwarz097.kezoumod.mixin;

import com.schwarz097.kezoumod.config.KezouConfig;

import com.schwarz097.kezoumod.effect.EarthSinkEffect;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class EarthSinkMovementMixin {

    @Shadow
    protected boolean jumping;

    @Inject(
            method = "handleRelativeFrictionAndCalculateMovement",
            at = @At("RETURN"),
            cancellable = true
    )
    private void kezoumod$earthSinkClimb(
            Vec3 movementInput,
            float friction,
            CallbackInfoReturnable<Vec3> cir) {

        LivingEntity entity = (LivingEntity) (Object) this;

        if (!EarthSinkEffect.isCaster(entity) && !EarthSinkEffect.isEarthWalker(entity)) return;

        if (!EarthSinkEffect.isInside(entity)) return;

        if (!jumping) return;

        Vec3 motion = cir.getReturnValue();

        cir.setReturnValue(new Vec3(
                motion.x,
                Math.max(motion.y, (EarthSinkEffect.isEarthWalker(entity) ? KezouConfig.value(KezouConfig.EARTH_WALK_CLIMB) : KezouConfig.value(KezouConfig.EARTH_CLIMB))),
                motion.z
        ));
    }
}
