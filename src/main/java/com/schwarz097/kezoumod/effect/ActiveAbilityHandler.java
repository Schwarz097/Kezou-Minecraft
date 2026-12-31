package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.data.CompassState;
import com.schwarz097.kezoumod.item.CompassInventoryHandler;
import com.schwarz097.kezoumod.model.Divination;
import com.schwarz097.kezoumod.registry.ModDataComponents;
import com.schwarz097.kezoumod.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class ActiveAbilityHandler {
    public static ItemStack getActiveCompass(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return ItemStack.EMPTY;
        ItemStack stack = CompassInventoryHandler.battleCompass(player);
        if (stack.isEmpty()) return ItemStack.EMPTY;
        CompassState state = stack.get(ModDataComponents.COMPASS_STATE.get());
        if (state == null) return ItemStack.EMPTY;
        if (stack.is(ModItems.DIVINATION_COMPASS.get())
                && state.effectRemainingTicks(player.level().getGameTime()) <= 0) return ItemStack.EMPTY;
        return stack;
    }

    public static int remainingEffectTicks(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.is(ModItems.HEAVEN_COMPASS.get())) return -1;
        CompassState state = stack.get(ModDataComponents.COMPASS_STATE.get());
        return state == null ? 0 : (int) state.effectRemainingTicks(player.level().getGameTime());
    }

    public static Divination getActiveDivination(ServerPlayer player) {
        ItemStack stack = getActiveCompass(player);
        if (stack.isEmpty()) return null;
        CompassState state = stack.get(ModDataComponents.COMPASS_STATE.get());
        return state == null ? null : state.toDivination();
    }

    public static void activate(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        if (HeavenfallEffect.cancelUse(player)) return;
        if (EarthSinkEffect.cancelUse(player)) return;
        Divination divination = getActiveDivination(player);
        if (divination == null) return;
        switch (divination.getUse()) {
            case QIAN -> HeavenfallEffect.applyUse(player);
            case KUN -> EarthSinkEffect.applyUse(player);
            default -> {}
        }
    }
}
