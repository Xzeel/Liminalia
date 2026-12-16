/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.util;

public final class TextUtil {
    private TextUtil() {
    }

    public static String formatCounter(String format, int count, int total) {
        return format.replace("{count}", Integer.toString(count))
                .replace("{total}", total > 0 ? Integer.toString(total) : "?");
    }

    public static String prettify(String path) {
        String leaf = path.substring(path.lastIndexOf('/') + 1);
        StringBuilder result = new StringBuilder(leaf.length());
        for (String word : leaf.split("[_\\-.]+")) {
            if (word.isEmpty()) {
                continue;
            }
            if (!result.isEmpty()) {
                result.append(' ');
            }
            result.append(Character.toUpperCase(word.charAt(0))).append(word, 1, word.length());
        }
        return result.isEmpty() ? path : result.toString();
    }
}
