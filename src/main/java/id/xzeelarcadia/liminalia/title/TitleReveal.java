/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

public final class TitleReveal {
    private TitleReveal() {
    }

    public static int typingTicks(int totalChars, float charsPerTick) {
        if (totalChars <= 0 || charsPerTick <= 0.0F) {
            return 0;
        }
        return (int) Math.ceil(totalChars / charsPerTick);
    }

    public static int visibleChars(float ageTicks, float charsPerTick, int totalChars) {
        return Math.clamp((long) Math.floor(ageTicks * charsPerTick), 0, Math.max(0, totalChars));
    }
}
