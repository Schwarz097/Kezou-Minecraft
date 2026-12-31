package com.schwarz097.kezoumod.mixin;

import com.schwarz097.kezoumod.registry.ModEffects;
import com.schwarz097.kezoumod.config.KezouConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class DownedMovementMixin {

    @ModifyVariable(
            method = "move",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private Vec3 restrictMovement(Vec3 movement) {

        if ((Object) this instanceof LivingEntity entity
                && entity.hasEffect(ModEffects.MOUNTAIN_SEAL)) {

            Vec3 velocity = entity.getDeltaMovement();

            double horizontal = 1.0 - KezouConfig.value(KezouConfig.MOUNTAIN_MOVEMENT);
            double upward = 1.0 - KezouConfig.value(KezouConfig.MOUNTAIN_JUMP);
            entity.setDeltaMovement(
                    velocity.x * horizontal,
                    velocity.y > 0 ? velocity.y * upward : velocity.y,
                    velocity.z * horizontal
            );

            return new Vec3(
                    movement.x * horizontal,
                    movement.y > 0 ? movement.y * upward : movement.y,
                    movement.z * horizontal
            );
        }

        return movement;
    }
}
