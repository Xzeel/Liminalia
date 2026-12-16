/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import id.xzeelarcadia.liminalia.config.DimensionTitleSettings;
import id.xzeelarcadia.liminalia.config.GradientDirection;
import id.xzeelarcadia.liminalia.config.ParticleStyle;
import id.xzeelarcadia.liminalia.config.RevealStyle;
import id.xzeelarcadia.liminalia.config.SlideDirection;
import id.xzeelarcadia.liminalia.config.SlideEasing;
import id.xzeelarcadia.liminalia.config.TitleSettings;

import java.util.List;

final class TitleRows {
    private static final TextRule COLOR = TextRule.color(false);
    private static final TextRule OPTIONAL_COLOR = TextRule.color(true);

    private TitleRows() {
    }

    static void core(List<SettingRow> out, TitleSettings s, TitleSettings d) {
        out.add(Rows.toggle("enabled", () -> s.enabled, value -> s.enabled = value, d.enabled));
        out.add(Rows.number("scale", NumberSpec.decimal(TitleSettings.MIN_SCALE, TitleSettings.MAX_SCALE, 0.1, 1),
                () -> s.scale, value -> s.scale = (float) value, d.scale));
        out.add(Rows.toggle("adaptive_color", () -> s.adaptiveColor, value -> s.adaptiveColor = value, d.adaptiveColor));
        out.add(Rows.text("color", () -> s.color, value -> s.color = value, COLOR, d.color));
        out.add(Rows.number("fade_in_ticks", NumberSpec.whole(0, 200, 1),
                () -> s.fadeInTicks, value -> s.fadeInTicks = (int) value, d.fadeInTicks));
        out.add(Rows.number("display_ticks", NumberSpec.whole(0, 400, 5),
                () -> s.displayTicks, value -> s.displayTicks = (int) value, d.displayTicks));
        out.add(Rows.number("fade_out_ticks", NumberSpec.whole(0, 200, 1),
                () -> s.fadeOutTicks, value -> s.fadeOutTicks = (int) value, d.fadeOutTicks));
        out.add(Rows.choice("reveal_style", RevealStyle.class, () -> s.revealStyle, value -> s.revealStyle = value, d.revealStyle));
        out.add(Rows.number("typewriter_chars_per_tick", NumberSpec.decimal(0.1, 10.0, 0.1, 1),
                () -> s.typewriterCharsPerTick, value -> s.typewriterCharsPerTick = (float) value, d.typewriterCharsPerTick));
        out.add(Rows.toggle("typewriter_caret", () -> s.typewriterCaret, value -> s.typewriterCaret = value, d.typewriterCaret));
        out.add(Rows.choice("slide_direction", SlideDirection.class,
                () -> s.slideDirection, value -> s.slideDirection = value, d.slideDirection));
        out.add(Rows.number("x_position", NumberSpec.decimal(0.0, 1.0, 0.01, 2),
                () -> s.xPosition, value -> s.xPosition = (float) value, d.xPosition));
        out.add(Rows.number("y_position", NumberSpec.decimal(0.0, 1.0, 0.01, 2),
                () -> s.yPosition, value -> s.yPosition = (float) value, d.yPosition));
        out.add(Rows.toggle("shadow", () -> s.shadow, value -> s.shadow = value, d.shadow));
        out.add(Rows.toggle("gradient_enabled", () -> s.gradientEnabled, value -> s.gradientEnabled = value, d.gradientEnabled));
        out.add(Rows.text("gradient_color_start", () -> s.gradientColorStart, value -> s.gradientColorStart = value,
                OPTIONAL_COLOR, d.gradientColorStart));
        out.add(Rows.text("gradient_color_end", () -> s.gradientColorEnd, value -> s.gradientColorEnd = value,
                COLOR, d.gradientColorEnd));
        out.add(Rows.toggle("subtitle_enabled", () -> s.subtitleEnabled, value -> s.subtitleEnabled = value, d.subtitleEnabled));
        out.add(Rows.number("subtitle_scale", NumberSpec.decimal(0.3, 1.0, 0.05, 2),
                () -> s.subtitleScale, value -> s.subtitleScale = (float) value, d.subtitleScale));
        out.add(Rows.toggle("accent_particles", () -> s.accentParticles, value -> s.accentParticles = value, d.accentParticles));
        out.add(Rows.toggle("title_echo", () -> s.titleEcho, value -> s.titleEcho = value, d.titleEcho));
        out.add(Rows.toggle("play_sound", () -> s.playSound, value -> s.playSound = value, d.playSound));
        out.add(Rows.number("sound_volume", NumberSpec.decimal(0.0, 1.0, 0.05, 2),
                () -> s.soundVolume, value -> s.soundVolume = (float) value, d.soundVolume));
        out.add(Rows.number("sound_pitch", NumberSpec.decimal(TitleSettings.MIN_PITCH, TitleSettings.MAX_PITCH, 0.05, 2),
                () -> s.soundPitch, value -> s.soundPitch = (float) value, d.soundPitch));
    }

    static void dimensionCore(List<SettingRow> out, DimensionTitleSettings s, DimensionTitleSettings d) {
        out.add(Rows.toggle("letterbox_enabled", () -> s.letterboxEnabled, value -> s.letterboxEnabled = value, d.letterboxEnabled));
        out.add(Rows.toggle("impact_flash", () -> s.impactFlash, value -> s.impactFlash = value, d.impactFlash));
    }

    static void effects(List<SettingRow> out, TitleSettings s, TitleSettings d) {
        out.add(Rows.number("slide_distance", NumberSpec.decimal(0.0, 1.0, 0.05, 2),
                () -> s.slideDistance, value -> s.slideDistance = (float) value, d.slideDistance));
        out.add(Rows.number("slide_ticks", NumberSpec.whole(0, TitleSettings.MAX_SLIDE_TICKS, 1),
                () -> s.slideTicks, value -> s.slideTicks = (int) value, d.slideTicks));
        out.add(Rows.choice("slide_easing", SlideEasing.class, () -> s.slideEasing, value -> s.slideEasing = value, d.slideEasing));
        out.add(Rows.choice("gradient_direction", GradientDirection.class,
                () -> s.gradientDirection, value -> s.gradientDirection = value, d.gradientDirection));
        out.add(Rows.toggle("outline", () -> s.outline, value -> s.outline = value, d.outline));
        out.add(Rows.text("outline_color", () -> s.outlineColor, value -> s.outlineColor = value, COLOR, d.outlineColor));
        out.add(Rows.toggle("background", () -> s.background, value -> s.background = value, d.background));
        out.add(Rows.text("background_color", () -> s.backgroundColor, value -> s.backgroundColor = value, COLOR, d.backgroundColor));
        out.add(Rows.number("background_opacity", NumberSpec.decimal(0.0, 1.0, 0.05, 2),
                () -> s.backgroundOpacity, value -> s.backgroundOpacity = (float) value, d.backgroundOpacity));
        out.add(Rows.choice("particle_style", ParticleStyle.class,
                () -> s.particleStyle, value -> s.particleStyle = value, d.particleStyle));
        out.add(Rows.number("particle_count", NumberSpec.whole(0, TitleSettings.MAX_PARTICLES, 1),
                () -> s.particleCount, value -> s.particleCount = (int) value, d.particleCount));
        out.add(Rows.number("echo_layers", NumberSpec.whole(1, TitleSettings.MAX_ECHO_LAYERS, 1),
                () -> s.echoLayers, value -> s.echoLayers = (int) value, d.echoLayers));
        out.add(Rows.number("echo_offset", NumberSpec.decimal(0.0, TitleSettings.MAX_ECHO_OFFSET, 0.5, 1),
                () -> s.echoOffset, value -> s.echoOffset = (float) value, d.echoOffset));
    }

    static void cinematic(List<SettingRow> out, DimensionTitleSettings s, DimensionTitleSettings d) {
        out.add(Rows.number("letterbox_height", NumberSpec.decimal(0.0, 0.3, 0.01, 2),
                () -> s.letterboxHeight, value -> s.letterboxHeight = (float) value, d.letterboxHeight));
        out.add(Rows.number("letterbox_opacity", NumberSpec.decimal(0.0, 1.0, 0.05, 2),
                () -> s.letterboxOpacity, value -> s.letterboxOpacity = (float) value, d.letterboxOpacity));
        out.add(Rows.number("impact_flash_intensity", NumberSpec.decimal(0.0, 1.0, 0.05, 2),
                () -> s.impactFlashIntensity, value -> s.impactFlashIntensity = (float) value, d.impactFlashIntensity));
        out.add(Rows.number("impact_flash_ticks", NumberSpec.whole(4, 12, 1),
                () -> s.impactFlashTicks, value -> s.impactFlashTicks = (int) value, d.impactFlashTicks));
    }
}
