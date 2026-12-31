package com.schwarz097.kezoumod.model;

public enum HeavenlyStems {
    JIA(1, "甲", YinYang.YANG, Attribute.MU),
    YI(2, "乙", YinYang.YIN, Attribute.MU),
    BING(3, "丙", YinYang.YANG, Attribute.HUO),
    DING(4, "丁", YinYang.YIN, Attribute.HUO),
    WU(5, "戊", YinYang.YANG, Attribute.TU),
    JI(6, "己", YinYang.YIN, Attribute.TU),
    GENG(7, "庚", YinYang.YANG, Attribute.JIN),
    XIN(8, "辛", YinYang.YIN, Attribute.JIN),
    REN(9, "壬", YinYang.YANG, Attribute.SHUI),
    GUI(10, "癸", YinYang.YIN, Attribute.SHUI);
    private final int order;
    private final String actrul;
    private final YinYang yinyang;

    private final Attribute attribute;

    HeavenlyStems(int order, String actrul, YinYang yinyang, Attribute attribute){
        this.order = order;
        this.actrul = actrul;
        this.yinyang = yinyang;
        this.attribute = attribute;
    }
}
