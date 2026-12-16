/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

public final class DimensionTitleSettings extends TitleSettings {
    public boolean letterboxEnabled = true;
    public float letterboxHeight = 0.10F;
    public float letterboxOpacity = 0.9F;
    public boolean impactFlash = true;
    public float impactFlashIntensity = 0.35F;
    public int impactFlashTicks = 8;

    static DimensionTitleSettings defaults() {
        DimensionTitleSettings settings = new DimensionTitleSettings();
        settings.scale = 2.8F;
        settings.color = "FFD700";
        settings.adaptiveColor = false;
        settings.fadeInTicks = 15;
        settings.displayTicks = 70;
        settings.fadeOutTicks = 25;
        settings.yPosition = 0.22F;
        settings.slideDirection = SlideDirection.BOTTOM;
        settings.gradientEnabled = true;
        settings.gradientColorEnd = "FF8C00";
        settings.soundVolume = 0.85F;
        settings.soundPitch = 0.95F;
        return settings;
    }

    @Override
    void sanitize(TitleSettings defaults) {
        super.sanitize(defaults);
        letterboxHeight = finite(letterboxHeight, 0.0F, 0.3F, 0.10F);
        letterboxOpacity = finite(letterboxOpacity, 0.0F, 1.0F, 0.9F);
        impactFlashIntensity = finite(impactFlashIntensity, 0.0F, 1.0F, 0.35F);
        impactFlashTicks = Math.clamp(impactFlashTicks, 4, 12);
    }
}
