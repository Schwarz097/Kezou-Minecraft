package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.effect.EarthSinkEffect;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;

@EventBusSubscriber(modid = KezouMod.MODID, value = Dist.CLIENT)
public final class EarthWalkView {
    @SubscribeEvent
    public static void onOverlay(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.BLOCK
                && EarthSinkEffect.isEarthWalker(event.getPlayer())) {
            event.setCanceled(true);
        }
    }
}
