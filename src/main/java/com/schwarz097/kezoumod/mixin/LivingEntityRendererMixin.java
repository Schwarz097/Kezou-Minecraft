package com.schwarz097.kezoumod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.schwarz097.kezoumod.client.DownedAnimation;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void kezoumod$downedRotation(LivingEntity entity, PoseStack poseStack,
                                        float bob, float bodyYaw, float partialTick,
                                        float scale, CallbackInfo ci) {
        float progress = DownedAnimation.progress(entity, partialTick);
        if (progress <= 0.0F) return;

        poseStack.translate(0.0, entity.getBbWidth() * 0.5F * progress, 0.0);
        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F * progress));
    }
}
