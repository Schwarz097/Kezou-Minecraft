package com.schwarz097.kezoumod.model;

public enum AcquiredTrigram {
    KAN(1, "坎", Attribute.SHUI),
    KUN(2, "坤", Attribute.TU),
    ZHEN(3, "震", Attribute.MU),
    XUN(4, "巽", Attribute.MU),
    QIAN(6, "乾", Attribute.JIN),
    DUI(7, "兑", Attribute.JIN),
    GEN(8, "艮", Attribute.TU),
    LI(9, "离", Attribute.HUO);
    private final int order;
    private final String actrul;
    private final Attribute attribute;
    AcquiredTrigram(int order, String actrul, Attribute attribute){
        this.order = order;
        this.actrul = actrul;
        this.attribute = attribute;
    }

    private static final AcquiredTrigram[] DIRECTIONS = {
            KAN, GEN, ZHEN, XUN, LI, KUN, DUI, QIAN
    };

    public static AcquiredTrigram fromAzimuth(double azimuth) {
        azimuth = (azimuth % 360 + 360) % 360;
        int index = (int) ((azimuth + 22.5) / 45) % 8;
        return DIRECTIONS[index];
    }

    public CongenitalTrigram toCongenital() {
        return CongenitalTrigram.valueOf(this.name());
    }

    public String getActrul() {
        return actrul;
    }
}
