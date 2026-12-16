/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.SlideDirection;
import id.xzeelarcadia.liminalia.config.SlideEasing;

public record Slide(SlideDirection direction, float distance, int ticks, SlideEasing easing) {
    public static final Slide NONE = new Slide(SlideDirection.NONE, 0.0F, 0, SlideEasing.LINEAR);

    public record Offset(float x, float y) {
        public static final Offset ZERO = new Offset(0.0F, 0.0F);
    }

    public boolean active() {
        return direction != SlideDirection.NONE && direction != SlideDirection.RANDOM && distance > 0.0F && ticks > 0;
    }

    public Offset offsetAt(float age, int screenWidth, int screenHeight) {
        if (distance <= 0.0F || ticks <= 0) {
            return Offset.ZERO;
        }
        float remaining = 1.0F - easing.apply(age / ticks);
        return switch (direction) {
            case LEFT -> new Offset(-distance * screenWidth * remaining, 0.0F);
            case RIGHT -> new Offset(distance * screenWidth * remaining, 0.0F);
            case TOP -> new Offset(0.0F, -distance * screenHeight * remaining);
            case BOTTOM -> new Offset(0.0F, distance * screenHeight * remaining);
            case NONE, RANDOM -> Offset.ZERO;
        };
    }
}
