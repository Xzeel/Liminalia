/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

public record TitleEffects(Slide slide, Gradient gradient, TitleEcho echo, Flash flash, int typingDelay) {
    public static final TitleEffects NONE = new TitleEffects(Slide.NONE, null, null, null, 0);
}
