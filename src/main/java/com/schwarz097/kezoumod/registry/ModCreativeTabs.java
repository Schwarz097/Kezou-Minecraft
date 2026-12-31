package com.schwarz097.kezoumod.registry;

import com.schwarz097.kezoumod.KezouMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, KezouMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> KEZOU =
            TABS.register("kezou", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.kezoumod.kezou"))
                    .icon(() -> new ItemStack(ModItems.DIVINATION_COMPASS.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.DIVINATION_PAPER.get());
                        output.accept(ModItems.DIVINATION_COMPASS.get());
                        output.accept(ModItems.HEAVEN_COMPASS.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
