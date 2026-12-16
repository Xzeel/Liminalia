/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import id.xzeelarcadia.liminalia.util.ColorUtil;
import id.xzeelarcadia.liminalia.util.UrlValidator;

import java.util.function.Predicate;

public record TextRule(int maxLength, Predicate<String> validator, boolean color) {
    public static TextRule plain(int maxLength) {
        return new TextRule(maxLength, _ -> true, false);
    }

    public static TextRule color(boolean allowEmpty) {
        return new TextRule(7, value -> allowEmpty && value.isEmpty() || ColorUtil.parseRgb(value).isPresent(), true);
    }

    public static TextRule url() {
        return new TextRule(UrlValidator.MAX_LENGTH, UrlValidator::isAcceptable, false);
    }

    public boolean accepts(String value) {
        return value.length() <= maxLength && validator.test(value);
    }
}
