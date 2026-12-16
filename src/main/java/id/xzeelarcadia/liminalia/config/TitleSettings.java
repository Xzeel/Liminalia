/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

import id.xzeelarcadia.liminalia.util.ColorUtil;

public class TitleSettings {
    public static final float MIN_SCALE = 0.5F;
    public static final float MAX_SCALE = 8.0F;
    public static final int MAX_PHASE_TICKS = 1200;
    public static final float MIN_PITCH = 0.5F;
    public static final float MAX_PITCH = 2.0F;
    public static final int MAX_PARTICLES = 64;
    public static final int MAX_SLIDE_TICKS = 100;
    public static final int MAX_ECHO_LAYERS = 3;
    public static final float MAX_ECHO_OFFSET = 32.0F;

    public boolean enabled = true;
    public float scale = 1.6F;
    public String color = "FFFFFF";
    public boolean adaptiveColor = true;
    public int fadeInTicks = 12;
    public int displayTicks = 45;
    public int fadeOutTicks = 18;
    public RevealStyle revealStyle = RevealStyle.FADE;
    public float typewriterCharsPerTick = 1.0F;
    public boolean typewriterCaret = true;
    public SlideDirection slideDirection = SlideDirection.NONE;
    public float slideDistance = 0.25F;
    public int slideTicks = 14;
    public SlideEasing slideEasing = SlideEasing.EASE_OUT;
    public boolean gradientEnabled = false;
    public String gradientColorStart = "";
    public String gradientColorEnd = "A0C4FF";
    public GradientDirection gradientDirection = GradientDirection.HORIZONTAL;
    public float xPosition = 0.5F;
    public float yPosition = 0.25F;
    public boolean shadow = true;
    public boolean outline = false;
    public String outlineColor = "000000";
    public boolean background = false;
    public String backgroundColor = "000000";
    public float backgroundOpacity = 0.4F;
    public boolean subtitleEnabled = true;
    public float subtitleScale = 0.55F;
    public boolean accentParticles = true;
    public ParticleStyle particleStyle = ParticleStyle.SPARKLE;
    public int particleCount = 16;
    public boolean titleEcho = true;
    public int echoLayers = 2;
    public float echoOffset = 4.0F;
    public boolean playSound = true;
    public float soundVolume = 0.7F;
    public float soundPitch = 1.0F;

    static TitleSettings biomeDefaults() {
        return new TitleSettings();
    }

    void sanitize(TitleSettings defaults) {
        scale = finite(scale, MIN_SCALE, MAX_SCALE, defaults.scale);
        color = ColorUtil.normalize(color, defaults.color);
        fadeInTicks = Math.clamp(fadeInTicks, 0, MAX_PHASE_TICKS);
        displayTicks = Math.clamp(displayTicks, 0, MAX_PHASE_TICKS);
        fadeOutTicks = Math.clamp(fadeOutTicks, 0, MAX_PHASE_TICKS);
        revealStyle = revealStyle == null ? defaults.revealStyle : revealStyle;
        typewriterCharsPerTick = finite(typewriterCharsPerTick, 0.1F, 10.0F, defaults.typewriterCharsPerTick);
        slideDirection = slideDirection == null ? defaults.slideDirection : slideDirection;
        slideDistance = finite(slideDistance, 0.0F, 1.0F, defaults.slideDistance);
        slideTicks = Math.clamp(slideTicks, 0, MAX_SLIDE_TICKS);
        slideEasing = slideEasing == null ? defaults.slideEasing : slideEasing;
        gradientColorStart = gradientColorStart == null ? "" : ColorUtil.normalize(gradientColorStart, "");
        gradientColorEnd = ColorUtil.normalize(gradientColorEnd, defaults.gradientColorEnd);
        gradientDirection = gradientDirection == null ? defaults.gradientDirection : gradientDirection;
        xPosition = finite(xPosition, 0.0F, 1.0F, defaults.xPosition);
        yPosition = finite(yPosition, 0.0F, 1.0F, defaults.yPosition);
        outlineColor = ColorUtil.normalize(outlineColor, defaults.outlineColor);
        backgroundColor = ColorUtil.normalize(backgroundColor, defaults.backgroundColor);
        backgroundOpacity = finite(backgroundOpacity, 0.0F, 1.0F, defaults.backgroundOpacity);
        subtitleScale = finite(subtitleScale, 0.3F, 1.0F, defaults.subtitleScale);
        particleStyle = particleStyle == null ? defaults.particleStyle : particleStyle;
        particleCount = Math.clamp(particleCount, 0, MAX_PARTICLES);
        echoLayers = Math.clamp(echoLayers, 1, MAX_ECHO_LAYERS);
        echoOffset = finite(echoOffset, 0.0F, MAX_ECHO_OFFSET, defaults.echoOffset);
        soundVolume = finite(soundVolume, 0.0F, 1.0F, defaults.soundVolume);
        soundPitch = finite(soundPitch, MIN_PITCH, MAX_PITCH, defaults.soundPitch);
    }

    static float finite(float value, float min, float max, float fallback) {
        return Float.isFinite(value) ? Math.clamp(value, min, max) : fallback;
    }
}
