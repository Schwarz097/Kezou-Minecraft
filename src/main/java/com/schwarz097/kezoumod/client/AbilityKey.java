package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.network.ActivateAbilityRequest;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import com.schwarz097.kezoumod.item.CompassInventoryHandler;
import net.minecraft.world.InteractionHand;

import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(
        modid = KezouMod.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD
)
public class AbilityKey {

    private static KeyMapping activate;
    private static KeyMapping reading;
    private static boolean activateHeld;

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {

        activate = new KeyMapping(
                "key.kezoumod.activate_ability",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "key.categories.kezoumod"
        );

        reading = new KeyMapping(
                "key.kezoumod.open_reading",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "key.categories.kezoumod"
        );

        event.register(reading);

        event.register(activate);

        NeoForge.EVENT_BUS.addListener(AbilityKey::onClientTick);
    }

    private static void onClientTick(ClientTickEvent.Post event) {

        Minecraft mc = Minecraft.getInstance();

        boolean clicked = false;
        while (activate.consumeClick()) {
            clicked = true;
        }

        if (clicked && !activateHeld && mc.player != null && mc.screen == null) {
            PacketDistributor.sendToServer(new ActivateAbilityRequest());
        }

        activateHeld = activate.isDown();

        while (reading.consumeClick()) {
            if (mc.player != null && mc.screen == null
                    && CompassInventoryHandler.isCompass(
                    mc.player.getOffhandItem())) {
                KezouModClient.openCompass(InteractionHand.OFF_HAND);
            }
        }
    }
}
