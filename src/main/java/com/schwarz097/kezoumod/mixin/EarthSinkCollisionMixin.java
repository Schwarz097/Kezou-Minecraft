package com.schwarz097.kezoumod.mixin;

import com.schwarz097.kezoumod.effect.EarthSinkEffect;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class EarthSinkCollisionMixin {

    @Inject(
            method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void kezoumod$earthSinkCollision(
            BlockGetter getter,
            BlockPos pos,
            CollisionContext context,
            CallbackInfoReturnable<VoxelShape> cir) {

        if (!(context instanceof EntityCollisionContext ec)) {
            return;
        }

        if (!(ec.getEntity() instanceof LivingEntity entity)) {
            return;
        }

        if (entity.isSpectator()) return;

        if (!EarthSinkEffect.isAffectedBlock(entity, pos)) {
            return;
        }

        if ((EarthSinkEffect.isCaster(entity) || EarthSinkEffect.isEarthWalker(entity))
                && context.isAbove(Shapes.block(), pos, true)
                && !context.isDescending()) {
            return;
        }

        cir.setReturnValue(Shapes.empty());
    }

    @Inject(
            method = "entityInside",
            at = @At("TAIL")
    )
    private void kezoumod$earthSinkSlow(
            Level level,
            BlockPos pos,
            Entity entity,
            CallbackInfo ci) {

        if (!(entity instanceof LivingEntity living)) return;

        if (EarthSinkEffect.isEarthWalker(living)) return;

        if (entity.isSpectator()) return;

        if (!EarthSinkEffect.isSoftBlock(level, pos)) return;

        BlockState state = (BlockState) (Object) this;

        entity.makeStuckInBlock(
                state,
                EarthSinkEffect.movementMultiplier()
        );
    }
}
