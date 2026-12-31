package com.schwarz097.kezoumod.model;

import java.util.Arrays;

public enum CongenitalTrigram {
    QIAN(1, "乾", Attribute.JIN, new YinYang[]{YinYang.YANG, YinYang.YANG, YinYang.YANG}),
    DUI(2, "兑", Attribute.JIN, new YinYang[]{YinYang.YANG, YinYang.YANG, YinYang.YIN}),
    LI(3, "离", Attribute.HUO, new YinYang[]{YinYang.YANG, YinYang.YIN, YinYang.YANG}),
    ZHEN(4, "震", Attribute.MU, new YinYang[]{YinYang.YANG, YinYang.YIN, YinYang.YIN}),
    XUN(5, "巽", Attribute.MU, new YinYang[]{YinYang.YIN, YinYang.YANG, YinYang.YANG}),
    KAN(6, "坎", Attribute.SHUI, new YinYang[]{YinYang.YIN, YinYang.YANG, YinYang.YIN}),
    GEN(7, "艮", Attribute.TU, new YinYang[]{YinYang.YIN, YinYang.YIN, YinYang.YANG}),
    KUN(8, "坤", Attribute.TU, new YinYang[]{YinYang.YIN, YinYang.YIN, YinYang.YIN});
    private final int order;
    private final String actrul;
    private final Attribute attribute;
    private final YinYang[] lines;
    CongenitalTrigram(int order, String actrul, Attribute attribute, YinYang[] lines){
        this.order = order;
        this.actrul = actrul;
        this.attribute = attribute;
        this.lines = lines;
    }

    public YinYang getLine(int index) {
        return lines[index];
    }

    public static CongenitalTrigram fromLines(YinYang[] lines) {
        for (CongenitalTrigram trigram : values()) {
            if (Arrays.equals(trigram.lines, lines)) {
                return trigram;
            }
        }

        throw new IllegalArgumentException("Invalid lines");
    }

    public int getOrder() {
        return order;
    }

    public static CongenitalTrigram fromOrder(int order) {
        for (CongenitalTrigram trigram : values()) {
            if (trigram.order == order) {
                return trigram;
            }
        }
        throw new IllegalArgumentException("Invalid order");
    }

    public Attribute getAttribute() {
        return attribute;
    }

    public String getName() {
        return actrul;
    }
}
