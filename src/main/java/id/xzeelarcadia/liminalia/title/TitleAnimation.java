/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.RevealStyle;

public record TitleAnimation(int fadeInTicks, int displayTicks, int fadeOutTicks) {
    public static TitleAnimation plan(RevealStyle style, int fadeIn, int display, int fadeOut,
                                      int totalChars, float charsPerTick, int typingDelay) {
        if (style == RevealStyle.TYPEWRITER) {
            int delay = Math.max(0, typingDelay);
            return new TitleAnimation(delay, TitleReveal.typingTicks(totalChars, charsPerTick) + display, fadeOut);
        }
        return new TitleAnimation(fadeIn, display, fadeOut);
    }

    public static TitleAnimation overlay(TitleAnimation title, int fadeIn, int fadeOut) {
        int total = title.totalTicks();
        int in = Math.min(fadeIn, total / 2);
        int out = Math.min(fadeOut, total - in);
        return new TitleAnimation(in, total - in - out, out);
    }

    public int totalTicks() {
        return fadeInTicks + displayTicks + fadeOutTicks;
    }

    public float alphaAt(float age) {
        if (age < 0.0F || age >= totalTicks()) {
            return 0.0F;
        }
        if (age < fadeInTicks) {
            return smooth(age / fadeInTicks);
        }
        float fadeOutStart = (float) fadeInTicks + displayTicks;
        if (age < fadeOutStart) {
            return 1.0F;
        }
        return smooth(1.0F - (age - fadeOutStart) / fadeOutTicks);
    }

    private static float smooth(float progress) {
        float clamped = Math.clamp(progress, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }
}
