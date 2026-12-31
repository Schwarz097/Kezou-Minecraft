package com.schwarz097.kezoumod.item;

import com.schwarz097.kezoumod.client.KezouModClient;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DivinationCompassItem extends Item {

    public DivinationCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {

        ItemStack stack = player.getItemInHand(hand);

        if (hand == InteractionHand.OFF_HAND) {
            return InteractionResultHolder.pass(stack);
        }

        if (level.isClientSide()) {
            KezouModClient.openCompass(hand);
        }

        return InteractionResultHolder.sidedSuccess(
                stack, level.isClientSide());
    }
}
