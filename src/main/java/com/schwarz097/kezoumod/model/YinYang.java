package com.schwarz097.kezoumod.model;

public enum YinYang {
    YIN(false,"阴"),
    YANG(true,"阳");
    private final boolean yang;
    private final String actrul;

    YinYang(boolean yang, String actrul){
        this.yang = yang;
        this.actrul = actrul;
    }
}
