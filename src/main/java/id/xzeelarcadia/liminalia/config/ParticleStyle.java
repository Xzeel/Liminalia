/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

import com.google.gson.annotations.SerializedName;

public enum ParticleStyle {
    @SerializedName("sparkle")
    SPARKLE("sparkle"),
    @SerializedName("dot")
    DOT("dot"),
    @SerializedName("ember")
    EMBER("ember");

    private final String key;

    ParticleStyle(String key) {
        this.key = key;
    }

    @Override
    public String toString() {
        return key;
    }
}
