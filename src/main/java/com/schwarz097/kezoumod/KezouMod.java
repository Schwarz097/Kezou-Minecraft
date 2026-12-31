package com.schwarz097.kezoumod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import com.schwarz097.kezoumod.config.KezouConfig;
import net.neoforged.fml.common.Mod;
import com.schwarz097.kezoumod.registry.ModItems;
import com.schwarz097.kezoumod.registry.ModCreativeTabs;
import com.schwarz097.kezoumod.registry.ModDataComponents;
import com.schwarz097.kezoumod.network.CastRequest;
import com.schwarz097.kezoumod.network.DivinationRequestAction;
import com.schwarz097.kezoumod.network.DivinationRequestSync;
import com.schwarz097.kezoumod.network.RequestNeedleSync;
import com.schwarz097.kezoumod.network.CastCooldownSync;
import com.schwarz097.kezoumod.network.HeavenCastRequest;
import com.schwarz097.kezoumod.registry.ModEffects;
import com.schwarz097.kezoumod.network.ActivateAbilityRequest;

@Mod(KezouMod.MODID)
public class KezouMod {

    public static final String MODID = "kezoumod";

    public KezouMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, KezouConfig.SPEC, "kezoumod-server.toml");
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        ModDataComponents.TYPES.register(modEventBus);
        modEventBus.addListener(CastRequest::register);
        modEventBus.addListener(DivinationRequestAction::register);
        modEventBus.addListener(DivinationRequestSync::register);
        modEventBus.addListener(RequestNeedleSync::register);
        modEventBus.addListener(CastCooldownSync::register);
        modEventBus.addListener(HeavenCastRequest::register);
        modEventBus.addListener(ActivateAbilityRequest::register);
    }
}
