package com.schwarz097.kezoumod.effect;

import com.schwarz097.kezoumod.config.KezouConfig;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.phys.Vec3;

public class WindWallEffect {

    public static boolean reflect(
            Projectile projectile,
            Player defender,
            Vec3 hitPosition) {

        if (!(projectile.level() instanceof ServerLevel level)) {
            return false;
        }

        if (projectile.getOwner() == defender) return false;

        if (projectile instanceof ThrownEnderpearl
                || projectile instanceof FishingHook
                || projectile instanceof ThrownExperienceBottle) {
            return false;
        }

        Vec3 incoming = projectile.getDeltaMovement();

        if (incoming.lengthSqr() < 0.0001) return false;

        Entity owner = projectile instanceof ThrownTrident
                ? projectile.getOwner() : defender;

        boolean reflected = projectile.deflect(
                ProjectileDeflection.REVERSE,
                defender,
                owner,
                true
        );

        if (!reflected) return false;

        Vec3 outgoing = incoming.scale(-KezouConfig.value(KezouConfig.WALL_REFLECTION));

        projectile.setDeltaMovement(outgoing);
        projectile.hasImpulse = true;

        Vec3 position = hitPosition.add(
                outgoing.normalize().scale(0.2)
        );

        projectile.setPos(position.x, position.y, position.z);

        level.sendParticles(
                ParticleTypes.CLOUD,
                hitPosition.x,
                hitPosition.y,
                hitPosition.z,
                8, 0.15, 0.15, 0.15, 0.03
        );

        return true;
    }
}
