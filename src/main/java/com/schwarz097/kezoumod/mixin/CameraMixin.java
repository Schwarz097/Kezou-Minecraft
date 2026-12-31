package com.schwarz097.kezoumod.mixin;

import com.schwarz097.kezoumod.client.DownedAnimation;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow public abstract Vec3 getPosition();
    @Shadow protected abstract void setPosition(double x, double y, double z);

    @Inject(method = "setup", at = @At("TAIL"))
    private void kezoumod$lowerCamera(BlockGetter level, Entity entity,
                                      boolean detached, boolean mirrored,
                                      float partialTick, CallbackInfo ci) {
        if (detached || !(entity instanceof Player player) || player.isSpectator()) return;
        float progress = DownedAnimation.progress(player, partialTick);
        if (progress <= 0.0F) return;

        Vec3 pos = getPosition();
        double feet = player.yo + (player.getY() - player.yo) * partialTick;
        double drop = Math.max(0.0, pos.y - feet - 0.4);
        setPosition(pos.x, pos.y - drop * progress, pos.z);
    }
}
