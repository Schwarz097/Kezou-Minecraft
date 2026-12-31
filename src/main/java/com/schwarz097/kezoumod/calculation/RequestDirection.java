package com.schwarz097.kezoumod.calculation;

import com.schwarz097.kezoumod.model.AcquiredTrigram;
import com.schwarz097.kezoumod.model.CongenitalTrigram;

public final class RequestDirection {
    private RequestDirection() {}

    public static double absoluteAzimuth(double casterX, double casterZ,
                                         double requesterX, double requesterZ) {
        double dx = requesterX - casterX;
        double dz = requesterZ - casterZ;
        if (!Double.isFinite(dx) || !Double.isFinite(dz)
                || Math.hypot(dx, dz) < 0.000001) {
            throw new IllegalArgumentException("Invalid direction");
        }
        return (Math.toDegrees(Math.atan2(dx, -dz)) + 360.0) % 360.0;
    }

    public static double relativeAzimuth(double casterX, double casterZ,
                                         double requesterX, double requesterZ, double casterYaw) {
        if (!Double.isFinite(casterYaw)) throw new IllegalArgumentException("Invalid yaw");
        double azimuth = absoluteAzimuth(casterX, casterZ, requesterX, requesterZ);
        double heading = casterYaw + 180.0;
        return ((azimuth - heading + 180.0) % 360.0 + 360.0) % 360.0;
    }

    public static CongenitalTrigram lower(double casterX, double casterZ,
                                          double requesterX, double requesterZ, double casterYaw) {
        return AcquiredTrigram.fromAzimuth(relativeAzimuth(
                casterX, casterZ, requesterX, requesterZ, casterYaw)).toCongenital();
    }
}
