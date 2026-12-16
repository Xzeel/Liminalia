/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

import com.google.gson.annotations.SerializedName;

public enum SlideEasing {
    @SerializedName("linear")
    LINEAR("linear"),
    @SerializedName("ease_out")
    EASE_OUT("ease_out"),
    @SerializedName("ease_in_out")
    EASE_IN_OUT("ease_in_out");

    private final String key;

    SlideEasing(String key) {
        this.key = key;
    }

    public float apply(float progress) {
        float t = Math.clamp(progress, 0.0F, 1.0F);
        return switch (this) {
            case LINEAR -> t;
            case EASE_OUT -> 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
            case EASE_IN_OUT -> t * t * (3.0F - 2.0F * t);
        };
    }

    @Override
    public String toString() {
        return key;
    }
}
