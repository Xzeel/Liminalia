/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record NumberSpec(double min, double max, double step, int decimals) {
    public static NumberSpec whole(int min, int max, int step) {
        return new NumberSpec(min, max, step, 0);
    }

    public static NumberSpec decimal(double min, double max, double step, int decimals) {
        return new NumberSpec(min, max, step, decimals);
    }

    public double snap(double value) {
        double scale = Math.pow(10.0, decimals);
        double snapped = Math.round(value / step) * step;
        double rounded = Math.round(snapped * scale) / scale;
        return Math.clamp(rounded, min, max);
    }

    public double stepped(double current, int direction) {
        return snap(current + direction * step);
    }

    public double fraction(double value) {
        return max <= min ? 0.0 : Math.clamp((value - min) / (max - min), 0.0, 1.0);
    }

    public double fromFraction(double fraction) {
        return snap(min + Math.clamp(fraction, 0.0, 1.0) * (max - min));
    }

    public String format(double value) {
        if (decimals == 0) {
            return Long.toString(Math.round(value));
        }
        if (!Double.isFinite(value)) {
            return Double.toString(value);
        }
        return BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).toPlainString();
    }
}
