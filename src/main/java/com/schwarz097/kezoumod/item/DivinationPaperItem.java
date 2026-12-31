package com.schwarz097.kezoumod.item;

import com.schwarz097.kezoumod.client.KezouModClient;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DivinationPaperItem extends Item {
    public DivinationPaperItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) KezouModClient.openPaper(hand);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
