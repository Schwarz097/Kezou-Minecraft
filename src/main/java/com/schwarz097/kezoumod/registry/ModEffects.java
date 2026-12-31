package com.schwarz097.kezoumod.registry;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.effect.*;
import com.schwarz097.kezoumod.model.CongenitalTrigram;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, KezouMod.MODID);

    public static final DeferredHolder<MobEffect, MountainSealEffect> MOUNTAIN_SEAL =
            EFFECTS.register("downed", MountainSealEffect::new);
    public static final DeferredHolder<MobEffect, TribulationEffect> TRIBULATION =
            EFFECTS.register("tribulation", TribulationEffect::new);
    public static final DeferredHolder<MobEffect, WaterBaneEffect> WATER_BANE =
            EFFECTS.register("water_erosion", WaterBaneEffect::new);
    public static final DeferredHolder<MobEffect, WaterErosionEffect> WATER_EROSION =
            EFFECTS.register("sunder", WaterErosionEffect::new);
    public static final DeferredHolder<MobEffect, HeavenfallEffect> HEAVENFALL =
            EFFECTS.register("heavenfall", HeavenfallEffect::new);
    public static final DeferredHolder<MobEffect, EarthSinkEffect> EARTH_SINK =
            EFFECTS.register("earth_sink", EarthSinkEffect::new);
    public static final DeferredHolder<MobEffect, AbilityEffect> QIAN_BODY =
            EFFECTS.register("qian_body", () -> {
                AbilityEffect effect = new AbilityEffect(true);
                effect.addAttributeModifier(
                        NeoForgeMod.CREATIVE_FLIGHT,
                        ResourceLocation.fromNamespaceAndPath(KezouMod.MODID, "qian_flight"),
                        1.0, AttributeModifier.Operation.ADD_VALUE);
                return effect;
            });
    public static final DeferredHolder<MobEffect, AbilityEffect> QIAN_USE =
            EFFECTS.register("qian_use", () -> new AbilityEffect(false));
    public static final DeferredHolder<MobEffect, AbilityEffect> DUI_BODY =
            EFFECTS.register("dui_body", () -> new AbilityEffect(true));
    public static final DeferredHolder<MobEffect, AbilityEffect> DUI_USE =
            EFFECTS.register("dui_use", () -> new AbilityEffect(false));
    public static final DeferredHolder<MobEffect, AbilityEffect> LI_BODY =
            EFFECTS.register("li_body", () -> new AbilityEffect(true));
    public static final DeferredHolder<MobEffect, AbilityEffect> LI_USE =
            EFFECTS.register("li_use", () -> new AbilityEffect(false));
    public static final DeferredHolder<MobEffect, AbilityEffect> ZHEN_BODY =
            EFFECTS.register("zhen_body", () -> new AbilityEffect(true));
    public static final DeferredHolder<MobEffect, AbilityEffect> ZHEN_USE =
            EFFECTS.register("zhen_use", () -> new AbilityEffect(false));
    public static final DeferredHolder<MobEffect, AbilityEffect> XUN_BODY =
            EFFECTS.register("xun_body", () -> new AbilityEffect(true));
    public static final DeferredHolder<MobEffect, AbilityEffect> XUN_USE =
            EFFECTS.register("xun_use", () -> new AbilityEffect(false));
    public static final DeferredHolder<MobEffect, AbilityEffect> KAN_BODY =
            EFFECTS.register("kan_body", () -> new AbilityEffect(true));
    public static final DeferredHolder<MobEffect, AbilityEffect> KAN_USE =
            EFFECTS.register("kan_use", () -> new AbilityEffect(false));
    public static final DeferredHolder<MobEffect, AbilityEffect> GEN_BODY =
            EFFECTS.register("gen_body", () -> new AbilityEffect(true));
    public static final DeferredHolder<MobEffect, AbilityEffect> GEN_USE =
            EFFECTS.register("gen_use", () -> new AbilityEffect(false));
    public static final DeferredHolder<MobEffect, AbilityEffect> KUN_BODY =
            EFFECTS.register("kun_body", () -> new AbilityEffect(true));
    public static final DeferredHolder<MobEffect, AbilityEffect> KUN_USE =
            EFFECTS.register("kun_use", () -> new AbilityEffect(false));

    public static DeferredHolder<MobEffect, AbilityEffect> body(CongenitalTrigram trigram) {
        return switch (trigram) {
            case QIAN -> QIAN_BODY;
            case DUI -> DUI_BODY;
            case LI -> LI_BODY;
            case ZHEN -> ZHEN_BODY;
            case XUN -> XUN_BODY;
            case KAN -> KAN_BODY;
            case GEN -> GEN_BODY;
            case KUN -> KUN_BODY;
        };
    }

    public static DeferredHolder<MobEffect, AbilityEffect> use(CongenitalTrigram trigram) {
        return switch (trigram) {
            case QIAN -> QIAN_USE;
            case DUI -> DUI_USE;
            case LI -> LI_USE;
            case ZHEN -> ZHEN_USE;
            case XUN -> XUN_USE;
            case KAN -> KAN_USE;
            case GEN -> GEN_USE;
            case KUN -> KUN_USE;
        };
    }

    private ModEffects() {}
}
