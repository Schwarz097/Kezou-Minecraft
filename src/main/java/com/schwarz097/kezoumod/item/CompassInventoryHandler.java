package com.schwarz097.kezoumod.item;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = KezouMod.MODID)
public final class CompassInventoryHandler {
    private CompassInventoryHandler() {}

    public static boolean isCompass(ItemStack stack) {
        return stack.is(ModItems.DIVINATION_COMPASS.get()) || stack.is(ModItems.HEAVEN_COMPASS.get());
    }

    public static int count(Player player) {
        Inventory inventory = player.getInventory();
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (isCompass(stack)) total += stack.getCount();
        }
        return total;
    }

    private static ItemStack preferred(Player player) {
        if (isCompass(player.getOffhandItem())) return player.getOffhandItem();
        if (isCompass(player.getMainHandItem())) return player.getMainHandItem();
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (isCompass(stack)) return stack;
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack battleCompass(Player player) {
        if (isCompass(player.getOffhandItem()) || count(player) != 1) return ItemStack.EMPTY;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.items.size(); i++) {
            ItemStack stack = inventory.items.get(i);
            if (isCompass(stack)) return stack;
        }
        return ItemStack.EMPTY;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPickup(ItemEntityPickupEvent.Pre event) {
        if (isCompass(event.getItemEntity().getItem()) && count(event.getPlayer()) > 0) {
            event.setCanPickup(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) return;
        if (count(player) <= 1) return;

        Inventory inventory = player.getInventory();
        ItemStack keep = preferred(player);
        boolean changed = false;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!isCompass(stack)) continue;
            int excess = stack.getCount() - (stack == keep ? 1 : 0);
            if (excess <= 0) continue;

            ItemStack dropped = stack.copy();
            dropped.setCount(excess);
            ItemEntity item = new ItemEntity(player.level(), player.getX(), player.getY() + 0.5,
                    player.getZ(), dropped);
            item.setDefaultPickUpDelay();
            if (!player.level().addFreshEntity(item)) continue;
            stack.shrink(excess);
            if (stack.isEmpty()) inventory.setItem(i, ItemStack.EMPTY);
            changed = true;
        }
        if (changed) {
            inventory.setChanged();
            player.containerMenu.broadcastChanges();
            player.displayClientMessage(Component.translatable("message.kezoumod.one_compass"), true);
        }
    }
}
