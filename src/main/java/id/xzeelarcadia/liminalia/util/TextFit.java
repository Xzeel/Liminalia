/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.util;

import java.util.function.ToIntFunction;

public final class TextFit {
    private static final String ELLIPSIS = "...";

    private TextFit() {
    }

    public static String fit(String text, int maxWidth, ToIntFunction<String> widthOf) {
        if (maxWidth <= 0) {
            return "";
        }
        if (widthOf.applyAsInt(text) <= maxWidth) {
            return text;
        }
        int ellipsisWidth = widthOf.applyAsInt(ELLIPSIS);
        if (ellipsisWidth > maxWidth) {
            return "";
        }
        int low = 0;
        int high = text.length();
        while (low < high) {
            int middle = (low + high + 1) >>> 1;
            if (widthOf.applyAsInt(text.substring(0, middle)) + ellipsisWidth <= maxWidth) {
                low = middle;
            } else {
                high = middle - 1;
            }
        }
        return text.substring(0, low).stripTrailing() + ELLIPSIS;
    }
}
