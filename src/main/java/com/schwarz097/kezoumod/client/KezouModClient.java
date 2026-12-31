package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.registry.ModItems;
import com.schwarz097.kezoumod.network.RequestNeedleSync;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;

@Mod(value = KezouMod.MODID, dist = Dist.CLIENT)
public class KezouModClient {

    public KezouModClient(IEventBus modEventBus) {
        modEventBus.addListener(this::onClientSetup);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            registerNeedle(ModItems.DIVINATION_COMPASS.get());
            registerNeedle(ModItems.HEAVEN_COMPASS.get());
        });
    }

    private static void registerNeedle(Item item) {
        ItemProperties.register(
                item,
                ResourceLocation.fromNamespaceAndPath(KezouMod.MODID, "needle_angle"),
                (stack, level, entity, seed) -> {
                    if (entity == null) return 0.0F;
                    float bearing = 0;
                    Minecraft mc = Minecraft.getInstance();
                    if (entity == mc.player && mc.player != null && mc.player.getOffhandItem().is(item)) {
                        bearing = RequestNeedleSync.clientBearing();
                    }
                    int frame = Math.floorMod(Math.round((entity.getYRot() - bearing) / 22.5F), 16);
                    return frame / 16.0F;
                }
        );
    }

    public static void openPaper(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new DivinationPaperScreen(hand));
    }

    public static void openCompass(InteractionHand hand) {
        Minecraft.getInstance().setScreen(
                new DivinationCompassScreen(hand));
    }
    public static void openHeavenCompass(InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND) {
            openCompass(hand);
        } else {
            Minecraft.getInstance().setScreen(new HeavenCompassScreen(hand));
        }
    }
}
