package com.schwarz097.kezoumod.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class AbilityEffect extends MobEffect {
    public AbilityEffect(boolean body) {
        super(MobEffectCategory.BENEFICIAL, body ? 0x262626 : 0xEFEFEF);
    }
}
