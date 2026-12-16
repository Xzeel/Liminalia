/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.util;

import java.util.Locale;
import java.util.OptionalInt;
import java.util.regex.Pattern;

public final class ColorUtil {
    public static final int NO_COLOR = -1;

    private static final Pattern HEX = Pattern.compile("[0-9a-fA-F]{6}");
    private static final float MIN_READABLE_VALUE = 0.82F;
    private static final float MAX_READABLE_SATURATION = 0.8F;

    private ColorUtil() {
    }

    public static OptionalInt parseRgb(String value) {
        if (value == null) {
            return OptionalInt.empty();
        }
        String hex = value.trim();
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        } else if (hex.startsWith("0x") || hex.startsWith("0X")) {
            hex = hex.substring(2);
        }
        return HEX.matcher(hex).matches() ? OptionalInt.of(Integer.parseInt(hex, 16)) : OptionalInt.empty();
    }

    public static String normalize(String value, String fallback) {
        OptionalInt rgb = parseRgb(value);
        return rgb.isPresent() ? toHex(rgb.getAsInt()) : fallback;
    }

    public static String toHex(int rgb) {
        return String.format(Locale.ROOT, "%06X", rgb & 0xFFFFFF);
    }

    public static int withAlpha(int rgb, float alpha) {
        int channel = Math.round(Math.clamp(alpha, 0.0F, 1.0F) * 255.0F);
        return channel << 24 | rgb & 0xFFFFFF;
    }

    public static int mix(int from, int to, float amount) {
        float t = Math.clamp(amount, 0.0F, 1.0F);
        int red = blend(from >> 16 & 0xFF, to >> 16 & 0xFF, t);
        int green = blend(from >> 8 & 0xFF, to >> 8 & 0xFF, t);
        int blue = blend(from & 0xFF, to & 0xFF, t);
        return red << 16 | green << 8 | blue;
    }

    public static int readable(int rgb) {
        float[] hsv = toHsv(rgb);
        return fromHsv(hsv[0], Math.min(hsv[1], MAX_READABLE_SATURATION), Math.max(hsv[2], MIN_READABLE_VALUE));
    }

    static float[] toHsv(int rgb) {
        float red = (rgb >> 16 & 0xFF) / 255.0F;
        float green = (rgb >> 8 & 0xFF) / 255.0F;
        float blue = (rgb & 0xFF) / 255.0F;
        float max = Math.max(red, Math.max(green, blue));
        float delta = max - Math.min(red, Math.min(green, blue));
        float hue;
        if (delta == 0.0F) {
            hue = 0.0F;
        } else if (max == red) {
            hue = (green - blue) / delta % 6.0F;
        } else if (max == green) {
            hue = (blue - red) / delta + 2.0F;
        } else {
            hue = (red - green) / delta + 4.0F;
        }
        hue /= 6.0F;
        if (hue < 0.0F) {
            hue += 1.0F;
        }
        return new float[]{hue, max == 0.0F ? 0.0F : delta / max, max};
    }

    static int fromHsv(float hue, float saturation, float value) {
        float chroma = value * saturation;
        float sector = ((hue % 1.0F) + 1.0F) % 1.0F * 6.0F;
        float second = chroma * (1.0F - Math.abs(sector % 2.0F - 1.0F));
        float offset = value - chroma;
        float[] rgb = switch (Math.min((int) sector, 5)) {
            case 0 -> new float[]{chroma, second, 0.0F};
            case 1 -> new float[]{second, chroma, 0.0F};
            case 2 -> new float[]{0.0F, chroma, second};
            case 3 -> new float[]{0.0F, second, chroma};
            case 4 -> new float[]{second, 0.0F, chroma};
            default -> new float[]{chroma, 0.0F, second};
        };
        return channel(rgb[0] + offset) << 16 | channel(rgb[1] + offset) << 8 | channel(rgb[2] + offset);
    }

    private static int blend(int from, int to, float amount) {
        return Math.round(from + (to - from) * amount);
    }

    private static int channel(float value) {
        return Math.clamp(Math.round(value * 255.0F), 0, 255);
    }
}
