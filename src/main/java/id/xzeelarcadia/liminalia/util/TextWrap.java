/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

public final class TextWrap {
    private TextWrap() {
    }

    public static List<String> wrap(String text, int maxWidth, ToIntFunction<String> widthOf) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            wrapParagraph(paragraph, maxWidth, widthOf, lines);
        }
        return List.copyOf(lines);
    }

    private static void wrapParagraph(String paragraph, int maxWidth, ToIntFunction<String> widthOf, List<String> lines) {
        if (paragraph.isBlank()) {
            lines.add("");
            return;
        }
        String current = "";
        for (String word : paragraph.strip().split(" +")) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (widthOf.applyAsInt(candidate) <= maxWidth) {
                current = candidate;
                continue;
            }
            if (!current.isEmpty()) {
                lines.add(current);
            }
            current = breakLongWord(word, maxWidth, widthOf, lines);
        }
        lines.add(current);
    }

    private static String breakLongWord(String word, int maxWidth, ToIntFunction<String> widthOf, List<String> lines) {
        String rest = word;
        while (widthOf.applyAsInt(rest) > maxWidth && rest.length() > 1) {
            int length = fittingLength(rest, maxWidth, widthOf);
            lines.add(rest.substring(0, length));
            rest = rest.substring(length);
        }
        return rest;
    }

    private static int fittingLength(String text, int maxWidth, ToIntFunction<String> widthOf) {
        int low = 1;
        int high = text.length() - 1;
        while (low < high) {
            int middle = (low + high + 1) >>> 1;
            if (widthOf.applyAsInt(text.substring(0, middle)) <= maxWidth) {
                low = middle;
            } else {
                high = middle - 1;
            }
        }
        return low;
    }
}
