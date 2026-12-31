package com.schwarz097.kezoumod.model;

import java.net.MalformedURLException;

public enum Attribute {
    JIN("金"),
    MU("木"),
    SHUI("水"),
    HUO("火"),
    TU("土");

    private String actrul;

    Attribute(String actrul){
        this.actrul = actrul;
    }

    public boolean generates(Attribute other) {
        switch (this) {
            case MU: return other == HUO;
            case HUO: return other == TU;
            case TU: return other == JIN;
            case JIN: return other == SHUI;
            case SHUI: return other == MU;
            default: return false;
        }
    }

    public boolean overcomes(Attribute other) {
        switch (this) {
            case MU: return other == TU;
            case TU: return other == SHUI;
            case SHUI: return other == HUO;
            case HUO: return other == JIN;
            case JIN: return other == MU;
            default: return false;
        }
    }
}
