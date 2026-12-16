/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

import com.google.gson.annotations.SerializedName;

public enum GradientDirection {
    @SerializedName("horizontal")
    HORIZONTAL("horizontal"),
    @SerializedName("vertical")
    VERTICAL("vertical");

    private final String key;

    GradientDirection(String key) {
        this.key = key;
    }

    @Override
    public String toString() {
        return key;
    }
}
