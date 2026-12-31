package com.schwarz097.kezoumod.registry;

import com.schwarz097.kezoumod.KezouMod;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.schwarz097.kezoumod.item.DivinationCompassItem;
import com.schwarz097.kezoumod.item.HeavenCompassItem;
import com.schwarz097.kezoumod.item.DivinationPaperItem;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(KezouMod.MODID);

    public static final DeferredItem<DivinationCompassItem> DIVINATION_COMPASS =
            ITEMS.registerItem(
                    "divination_compass",
                    DivinationCompassItem::new,
                    new Item.Properties().stacksTo(1)
            );
    public static final DeferredItem<HeavenCompassItem> HEAVEN_COMPASS =
            ITEMS.registerItem(
                    "heaven_compass",
                    HeavenCompassItem::new,
                    new Item.Properties().stacksTo(1)
            );
    public static final DeferredItem<DivinationPaperItem> DIVINATION_PAPER =
            ITEMS.registerItem("divination_paper", DivinationPaperItem::new, new Item.Properties());
}
