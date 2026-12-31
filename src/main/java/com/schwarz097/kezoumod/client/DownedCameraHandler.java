package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.KezouMod;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = KezouMod.MODID, value = Dist.CLIENT)
public final class DownedCameraHandler {
    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (event.getCamera().isDetached()) return;
        if (!(event.getCamera().getEntity() instanceof Player player)
                || player.isSpectator()) return;

        float progress = DownedAnimation.progress(player, (float) event.getPartialTick());
        event.setRoll(event.getRoll() + 90.0F * progress);
    }
}
