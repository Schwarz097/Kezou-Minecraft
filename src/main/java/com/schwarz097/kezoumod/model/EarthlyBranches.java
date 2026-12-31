package com.schwarz097.kezoumod.model;

public enum EarthlyBranches {
    ZI(1, "子", YinYang.YANG, Attribute.SHUI),
    CHOU(2, "丑", YinYang.YIN, Attribute.TU),
    YIN(3, "寅", YinYang.YANG, Attribute.MU),
    MAO(4, "卯", YinYang.YIN, Attribute.MU),
    CHEN(5, "辰", YinYang.YANG, Attribute.TU),
    SI(6, "巳", YinYang.YIN, Attribute.HUO),
    WU(7, "午", YinYang.YANG, Attribute.HUO),
    WEI(8, "未", YinYang.YIN, Attribute.TU),
    SHEN(9, "申", YinYang.YANG, Attribute.JIN),
    YOU(10, "酉", YinYang.YIN, Attribute.JIN),
    XU(11, "戌", YinYang.YANG, Attribute.TU),
    HAI(12, "亥", YinYang.YIN, Attribute.SHUI);
    private final int order;
    private final String actrul;
    private final YinYang yinyang;
    private final Attribute attribute;

    EarthlyBranches(int order, String actrul, YinYang yinyang, Attribute attribute){
        this.order = order;
        this.actrul = actrul;
        this.yinyang = yinyang;
        this.attribute = attribute;
    }
}
