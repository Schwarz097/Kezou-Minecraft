package com.schwarz097.kezoumod.mixin;

import com.schwarz097.kezoumod.effect.EarthSinkEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LevelRenderer.class)
public abstract class EarthWalkRenderMixin {
    @ModifyVariable(method = "setupRender", at = @At("HEAD"), ordinal = 1, argsOnly = true, require = 0)
    private boolean kezoumod$undergroundVisibility(boolean spectator) {
        LocalPlayer player = Minecraft.getInstance().player;
        return spectator || (player != null
                && Minecraft.getInstance().options.getCameraType().isFirstPerson()
                && EarthSinkEffect.isEarthWalker(player)
                && EarthSinkEffect.isHeadInside(player));
    }
}
