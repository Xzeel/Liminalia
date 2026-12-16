/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

import com.google.gson.annotations.SerializedName;

public enum RevealStyle {
    @SerializedName("fade")
    FADE("fade"),
    @SerializedName("typewriter")
    TYPEWRITER("typewriter");

    private final String key;

    RevealStyle(String key) {
        this.key = key;
    }

    @Override
    public String toString() {
        return key;
    }
}
