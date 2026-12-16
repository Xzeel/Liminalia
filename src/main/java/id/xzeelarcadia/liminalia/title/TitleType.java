/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

public enum TitleType {
    BIOME("biome"),
    DIMENSION("dimension");

    private final String key;

    TitleType(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }
}
