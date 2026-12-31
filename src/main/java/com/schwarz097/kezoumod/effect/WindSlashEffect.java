package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;

import com.schwarz097.kezoumod.KezouMod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = KezouMod.MODID)
public class WindSlashEffect {

    public static final ResourceKey<DamageType> DAMAGE_TYPE =
            ResourceKey.create(
                    Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath(
                            KezouMod.MODID, "wind_slash")
            );

    private record PendingSlash(
            ServerLevel level,
            UUID target,
            UUID attacker,
            long executeTime,
            boolean last,
            double x,
            double z
    ) {}

    private static final List<PendingSlash> PENDING =
            new ArrayList<>();

    public static void applyUse(
            LivingEntity attacker, LivingEntity target) {

        if (!(target.level() instanceof ServerLevel level)) return;

        long time = level.getGameTime();

        double x = attacker.getX() - target.getX();
        double z = attacker.getZ() - target.getZ();

        for (int i = 1; i <= KezouConfig.value(KezouConfig.WIND_COUNT); i++) {

            PENDING.add(new PendingSlash(
                    level,
                    target.getUUID(),
                    attacker.getUUID(),
                    time + (long) i * KezouConfig.value(KezouConfig.WIND_INTERVAL),
                    i == KezouConfig.value(KezouConfig.WIND_COUNT),
                    x, z
            ));
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {

        List<PendingSlash> ready = new ArrayList<>();

        PENDING.removeIf(slash -> {

            if (slash.level().getGameTime()
                    >= slash.executeTime()) {
                ready.add(slash);
                return true;
            }

            return false;
        });

        for (PendingSlash slash : ready) {
            executeSlash(slash);
        }
    }

    private static void executeSlash(PendingSlash slash) {

        ServerLevel level = slash.level();

        if (!(level.getEntity(slash.target())
                instanceof LivingEntity target)) return;

        if (!target.isAlive()) return;

        Entity attacker = level.getEntity(slash.attacker());

        DamageSource source = new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DAMAGE_TYPE),
                attacker
        );

        boolean damaged = target.hurt(source, KezouConfig.value(KezouConfig.WIND_DAMAGE).floatValue());

        if (!damaged) return;

        level.sendParticles(
                ParticleTypes.SWEEP_ATTACK,
                target.getX(),
                target.getY() + target.getBbHeight() / 2,
                target.getZ(),
                1, 0, 0, 0, 0
        );

        if (slash.last() && target.isAlive()) {
            target.knockback(
                    KezouConfig.value(KezouConfig.WIND_KNOCKBACK),
                    slash.x(),
                    slash.z()
            );
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
    }
}
