/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.DimensionTitleSettings;
import id.xzeelarcadia.liminalia.config.DiscoverySettings;
import id.xzeelarcadia.liminalia.config.LiminaliaConfig;
import id.xzeelarcadia.liminalia.config.RevealStyle;
import id.xzeelarcadia.liminalia.config.SlideDirection;
import id.xzeelarcadia.liminalia.config.TitleSettings;
import id.xzeelarcadia.liminalia.discovery.DiscoveryTracker;
import id.xzeelarcadia.liminalia.util.ColorUtil;
import id.xzeelarcadia.liminalia.util.TextUtil;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.OptionalInt;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

public final class TitleFactory {
    public enum Visit {
        TRACK,
        PREVIEW,
        PREVIEW_FIRST
    }

    private static final float BADGE_COLOR_LIGHTEN = 0.35F;
    private static final float SUBTITLE_COLOR_SOFTEN = 0.6F;
    private static final int SOFT_GRAY = 0xD0D0D0;

    private final Supplier<LiminaliaConfig> config;
    private final DiscoveryTracker discovery;
    private final RandomGenerator random;

    public TitleFactory(Supplier<LiminaliaConfig> config, DiscoveryTracker discovery, RandomGenerator random) {
        this.config = config;
        this.discovery = discovery;
        this.random = random;
    }

    public Title create(TitleType type, Identifier id, int adaptiveRgb, Visit visit, int total) {
        LiminaliaConfig current = config.get();
        TitleSettings settings = type == TitleType.BIOME ? current.biomeTitle : current.dimensionTitle;
        DiscoverySettings discoverySettings = current.discovery;
        String idText = id.toString();

        boolean firstVisit = discoverySettings.enabled && switch (visit) {
            case TRACK -> !discovery.isDiscovered(type, idText);
            case PREVIEW -> false;
            case PREVIEW_FIRST -> true;
        };
        boolean tracked = visit == Visit.TRACK && discoverySettings.enabled;

        String suffix = type.key() + "." + id.getNamespace() + "." + id.getPath().replace('/', '.');
        String overrideKey = "liminalia." + suffix;
        String name = translate(overrideKey, suffix, TextUtil.prettify(id.getPath()));
        String subtitle = settings.subtitleEnabled ? translate(overrideKey + ".subtitle", "", "") : "";

        int rgb = resolveColor(settings, discoverySettings, firstVisit, adaptiveRgb, overrideKey + ".color");
        SlideDirection direction = settings.slideDirection.resolve(random);
        boolean sliding = direction != SlideDirection.NONE && settings.slideDistance > 0.0F && settings.slideTicks > 0;
        int typingDelay = sliding && settings.revealStyle == RevealStyle.TYPEWRITER ? settings.slideTicks : 0;
        TitleAnimation animation = TitleAnimation.plan(settings.revealStyle, settings.fadeInTicks,
                settings.displayTicks, settings.fadeOutTicks, name.length() + subtitle.length(),
                settings.typewriterCharsPerTick, typingDelay);

        return new Title(type, idText, name, subtitle, rgb, firstVisit, tracked,
                firstVisit ? discoverySettings.badgeText : "",
                counter(type, discoverySettings, firstVisit, total),
                firstVisit ? discoverySettings.scaleMultiplier : 1.0F,
                firstVisit ? discoverySettings.soundPitchMultiplier : 1.0F,
                settings, animation, letterbox(type, settings, animation),
                effects(type, settings, animation, rgb, direction, typingDelay));
    }

    private String counter(TitleType type, DiscoverySettings settings, boolean firstVisit, int total) {
        if (type != TitleType.BIOME || !settings.enabled || !settings.explorationCounter) {
            return "";
        }
        int count = discovery.count(type) + (firstVisit ? 1 : 0);
        return count > 0 ? TextUtil.formatCounter(settings.counterFormat, count, total) : "";
    }

    private static TitleEffects effects(TitleType type, TitleSettings settings, TitleAnimation animation,
                                        int rgb, SlideDirection direction, int typingDelay) {
        Slide slide = direction == SlideDirection.NONE || settings.slideDistance <= 0.0F || settings.slideTicks <= 0
                ? Slide.NONE
                : new Slide(direction, settings.slideDistance,
                Math.min(settings.slideTicks, animation.totalTicks()), settings.slideEasing);
        Gradient gradient = settings.gradientEnabled
                ? new Gradient(ColorUtil.parseRgb(settings.gradientColorStart).orElse(rgb),
                ColorUtil.parseRgb(settings.gradientColorEnd).orElse(rgb), settings.gradientDirection)
                : null;
        TitleEcho echo = settings.titleEcho ? new TitleEcho(settings.echoLayers, settings.echoOffset) : null;
        Flash flash = null;
        if (type == TitleType.DIMENSION && settings instanceof DimensionTitleSettings dimension
                && dimension.impactFlash && dimension.impactFlashIntensity > 0.0F) {
            flash = new Flash(dimension.impactFlashIntensity,
                    Math.min(dimension.impactFlashTicks, animation.totalTicks()), rgb);
        }
        return new TitleEffects(slide, gradient, echo, flash, typingDelay);
    }

    public static int subtitleColor(int rgb) {
        return ColorUtil.mix(rgb, SOFT_GRAY, SUBTITLE_COLOR_SOFTEN);
    }

    public static int badgeColor(int rgb) {
        return ColorUtil.mix(rgb, 0xFFFFFF, BADGE_COLOR_LIGHTEN);
    }

    private static Letterbox letterbox(TitleType type, TitleSettings settings, TitleAnimation animation) {
        if (type == TitleType.DIMENSION && settings instanceof DimensionTitleSettings dimension
                && dimension.letterboxEnabled && dimension.letterboxHeight > 0.0F) {
            return new Letterbox(dimension.letterboxHeight, dimension.letterboxOpacity,
                    TitleAnimation.overlay(animation, settings.fadeInTicks, settings.fadeOutTicks));
        }
        return null;
    }

    private static int resolveColor(TitleSettings settings, DiscoverySettings discoverySettings,
                                    boolean firstVisit, int adaptiveRgb, String manualKey) {
        OptionalInt manual = ColorUtil.parseRgb(translate(manualKey, "", ""));
        if (manual.isPresent()) {
            return manual.getAsInt();
        }
        if (firstVisit) {
            OptionalInt accent = ColorUtil.parseRgb(discoverySettings.colorOverride);
            if (accent.isPresent()) {
                return accent.getAsInt();
            }
        }
        if (settings.adaptiveColor && adaptiveRgb != ColorUtil.NO_COLOR) {
            return ColorUtil.readable(adaptiveRgb);
        }
        return ColorUtil.parseRgb(settings.color).orElse(0xFFFFFF);
    }

    private static String translate(String primaryKey, String secondaryKey, String fallback) {
        Language language = Language.getInstance();
        if (language.has(primaryKey)) {
            return Component.translatable(primaryKey).getString();
        }
        if (!secondaryKey.isEmpty() && language.has(secondaryKey)) {
            return Component.translatable(secondaryKey).getString();
        }
        return fallback;
    }
}
