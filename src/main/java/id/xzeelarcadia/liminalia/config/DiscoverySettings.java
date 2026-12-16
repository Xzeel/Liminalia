/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

import id.xzeelarcadia.liminalia.util.ColorUtil;

public final class DiscoverySettings {
    public static final String DEFAULT_BADGE = "DISCOVERED";
    public static final int MAX_BADGE_LENGTH = 32;
    public static final String DEFAULT_COUNTER_FORMAT = "Discovered {count}";
    public static final int MAX_COUNTER_FORMAT_LENGTH = 64;

    public boolean enabled = true;
    public String badgeText = DEFAULT_BADGE;
    public float scaleMultiplier = 1.15F;
    public String colorOverride = "";
    public float soundPitchMultiplier = 1.15F;
    public boolean explorationCounter = true;
    public String counterFormat = DEFAULT_COUNTER_FORMAT;

    void sanitize() {
        String badge = badgeText == null ? "" : badgeText.strip();
        badgeText = badge.isEmpty() ? DEFAULT_BADGE : badge.substring(0, Math.min(badge.length(), MAX_BADGE_LENGTH));
        scaleMultiplier = TitleSettings.finite(scaleMultiplier, 1.0F, 2.0F, 1.15F);
        colorOverride = colorOverride == null ? "" : ColorUtil.normalize(colorOverride, "");
        soundPitchMultiplier = TitleSettings.finite(soundPitchMultiplier, TitleSettings.MIN_PITCH, TitleSettings.MAX_PITCH, 1.15F);
        String format = counterFormat == null ? "" : counterFormat.strip();
        counterFormat = format.isEmpty() ? DEFAULT_COUNTER_FORMAT
                : format.substring(0, Math.min(format.length(), MAX_COUNTER_FORMAT_LENGTH));
    }
}
