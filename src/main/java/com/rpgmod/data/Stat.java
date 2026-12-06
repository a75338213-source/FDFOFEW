package com.rpgmod.data;

public enum Stat {
    STR("str", "힘"), AGI("agi", "민첩"), VIT("vit", "체력"), INT("int", "지능"), SPI("spi", "정신력");

    public final String key;
    public final String displayName;

    Stat(String key, String displayName) {
        this.key = key;
        this.displayName = displayName;
    }
}
