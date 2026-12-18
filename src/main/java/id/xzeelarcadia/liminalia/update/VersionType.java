/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.update;

import java.util.Locale;
import java.util.Optional;

public enum VersionType {
    ALPHA,
    BETA,
    RELEASE;

    public static Optional<VersionType> fromApi(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "release" -> Optional.of(RELEASE);
            case "beta" -> Optional.of(BETA);
            case "alpha" -> Optional.of(ALPHA);
            default -> Optional.empty();
        };
    }

    public boolean atLeast(VersionType minimum) {
        return compareTo(minimum) >= 0;
    }
}
