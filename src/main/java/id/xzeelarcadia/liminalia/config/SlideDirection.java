/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

import com.google.gson.annotations.SerializedName;

import java.util.random.RandomGenerator;

public enum SlideDirection {
    @SerializedName("none")
    NONE("none"),
    @SerializedName("left")
    LEFT("left"),
    @SerializedName("right")
    RIGHT("right"),
    @SerializedName("top")
    TOP("top"),
    @SerializedName("bottom")
    BOTTOM("bottom"),
    @SerializedName("random")
    RANDOM("random");

    private static final SlideDirection[] CONCRETE = {LEFT, RIGHT, TOP, BOTTOM};

    private final String key;

    SlideDirection(String key) {
        this.key = key;
    }

    public SlideDirection resolve(RandomGenerator random) {
        return this == RANDOM ? CONCRETE[random.nextInt(CONCRETE.length)] : this;
    }

    @Override
    public String toString() {
        return key;
    }
}
