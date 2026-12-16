/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.GradientDirection;
import id.xzeelarcadia.liminalia.util.ColorUtil;

public record Gradient(int start, int end, GradientDirection direction) {
    public int colorAt(float position) {
        return ColorUtil.mix(start, end, position);
    }

    public int colorForChar(int index, int length) {
        return length <= 1 ? start : colorAt((float) index / (length - 1));
    }
}
