/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

public record Flash(float intensity, int ticks, int rgb) {
    public float alphaAt(float age) {
        if (ticks <= 0 || age < 0.0F || age >= ticks) {
            return 0.0F;
        }
        float remaining = 1.0F - age / ticks;
        return Math.clamp(intensity, 0.0F, 1.0F) * remaining * remaining;
    }
}
