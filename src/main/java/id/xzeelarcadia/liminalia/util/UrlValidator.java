/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

public final class UrlValidator {
    public static final int MAX_LENGTH = 256;

    private UrlValidator() {
    }

    public static Optional<URI> parse(String value) {
        if (value == null || value.isEmpty() || value.length() > MAX_LENGTH || hasWhitespace(value)) {
            return Optional.empty();
        }
        try {
            URI uri = new URI(value);
            boolean secure = "https".equalsIgnoreCase(uri.getScheme());
            boolean hasHost = uri.getHost() != null && !uri.getHost().isEmpty();
            return secure && hasHost && uri.getUserInfo() == null ? Optional.of(uri) : Optional.empty();
        } catch (URISyntaxException _) {
            return Optional.empty();
        }
    }

    public static boolean isAcceptable(String value) {
        return value.isEmpty() || parse(value).isPresent();
    }

    public static String clean(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.strip();
        return parse(trimmed).isPresent() ? trimmed : "";
    }

    private static boolean hasWhitespace(String value) {
        return value.chars().anyMatch(Character::isWhitespace);
    }
}
