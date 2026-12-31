package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;
import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.ResourceLocation;

@EventBusSubscriber(modid = KezouMod.MODID)
public class MountainSealEffect extends MobEffect {

    private static final String IMMUNITY_KEY = "kezoumod_mountain_seal_immune_until";

    public static void applyUse(LivingEntity target) {
        if (target.level().isClientSide()) return;
        if (target.hasEffect(ModEffects.MOUNTAIN_SEAL)) return;
        if (target.getPersistentData().getLong(IMMUNITY_KEY) > target.level().getGameTime()) return;

        target.addEffect(new MobEffectInstance(
                ModEffects.MOUNTAIN_SEAL, KezouConfig.value(KezouConfig.MOUNTAIN_DURATION), 0));
    }

    @SubscribeEvent
    public static void onExpired(MobEffectEvent.Expired event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance effect = event.getEffectInstance();
        if (entity.level().isClientSide() || effect == null
                || effect.getEffect().value() != ModEffects.MOUNTAIN_SEAL.get()) return;

        entity.getPersistentData().putLong(IMMUNITY_KEY,
                entity.level().getGameTime() + KezouConfig.value(KezouConfig.MOUNTAIN_IMMUNITY));
    }

    public MountainSealEffect() {
        super(MobEffectCategory.HARMFUL, 0x806234);

        addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                ResourceLocation.fromNamespaceAndPath(
                        "kezoumod", "downed_movement"),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                level -> -KezouConfig.value(KezouConfig.MOUNTAIN_MOVEMENT)
        );

        addAttributeModifier(
                Attributes.JUMP_STRENGTH,
                ResourceLocation.fromNamespaceAndPath(
                        "kezoumod", "downed_jump"),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                level -> -KezouConfig.value(KezouConfig.MOUNTAIN_JUMP)
        );

        addAttributeModifier(
                Attributes.KNOCKBACK_RESISTANCE,
                ResourceLocation.fromNamespaceAndPath(
                        "kezoumod", "downed_knockback"),
                AttributeModifier.Operation.ADD_VALUE,
                level -> KezouConfig.value(KezouConfig.MOUNTAIN_KNOCKBACK)
        );

        addAttributeModifier(
                Attributes.EXPLOSION_KNOCKBACK_RESISTANCE,
                ResourceLocation.fromNamespaceAndPath(
                        "kezoumod", "downed_explosion"),
                AttributeModifier.Operation.ADD_VALUE,
                level -> KezouConfig.value(KezouConfig.MOUNTAIN_EXPLOSION)
        );
    }
}
