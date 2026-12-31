package com.schwarz097.kezoumod.mixin;

import com.schwarz097.kezoumod.effect.EarthSinkEffect;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class EarthSinkLocalPlayerMixin {

    @Inject(
            method = "suffocatesAt",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kezoumod$earthSinkPreventPush(
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir) {

        LocalPlayer player = (LocalPlayer) (Object) this;

        if (EarthSinkEffect.isAffectedBlock(player, pos)) {
            cir.setReturnValue(false);
        }
    }
}
