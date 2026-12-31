package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.data.CompassState;
import com.schwarz097.kezoumod.model.Divination;
import com.schwarz097.kezoumod.registry.ModDataComponents;
import com.schwarz097.kezoumod.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(
        modid = KezouMod.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD
)
public final class CompassColors {
    private static final int GOLD = 0xFFB29655;
    private static final int JADE_INK = 0xFF283932;
    private static final int BODY = 0xFF101312;
    private static final int USE = 0xFFFFFFFF;
    private static final int HEAVEN_BODY = 0xFFE5BD64;

    private CompassColors() {}

    @SubscribeEvent
    public static void register(RegisterColorHandlersEvent.Item event) {
        event.register(CompassColors::color,
                ModItems.DIVINATION_COMPASS.get(), ModItems.HEAVEN_COMPASS.get());
    }

    private static int color(ItemStack stack, int tintIndex) {
        if (tintIndex < 0 || tintIndex >= 16) return 0xFFFFFFFF;

        boolean heavenly = stack.is(ModItems.HEAVEN_COMPASS.get());
        int normal = heavenly ? JADE_INK : GOLD;
        CompassState state = stack.get(ModDataComponents.COMPASS_STATE.get());
        if (state == null) return normal;

        if (!heavenly) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null
                    || state.effectRemainingTicks(minecraft.level.getGameTime()) <= 0) return normal;
        }

        Divination divination = state.toDivination();
        int order = tintIndex / 2 + 1;
        int result = colorFor(order, tintIndex % 2,
                divination.getBody().getOrder(),
                divination.getUse().getOrder(), normal);

        return heavenly && result == BODY ? HEAVEN_BODY : result;
    }

    static int colorFor(int order, int half, int body, int use, int normal) {
        if (order == body && order == use) return half == 0 ? BODY : USE;
        if (order == body) return BODY;
        if (order == use) return USE;
        return normal;
    }
}
