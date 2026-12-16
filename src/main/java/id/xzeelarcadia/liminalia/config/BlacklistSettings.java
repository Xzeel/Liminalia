/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

public final class BlacklistSettings {
    private static final Pattern ENTRY = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

    public List<String> biomes = new ArrayList<>();
    public List<String> dimensions = new ArrayList<>();

    void sanitize() {
        biomes = normalize(biomes);
        dimensions = normalize(dimensions);
    }

    public static Optional<String> parseEntry(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        String entry = raw.strip().toLowerCase(Locale.ROOT);
        if (entry.isEmpty()) {
            return Optional.empty();
        }
        String qualified = entry.indexOf(':') < 0 ? "minecraft:" + entry : entry;
        return ENTRY.matcher(qualified).matches() ? Optional.of(qualified) : Optional.empty();
    }

    private static List<String> normalize(List<String> entries) {
        if (entries == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(entries.stream()
                .filter(Objects::nonNull)
                .map(entry -> entry.trim().toLowerCase(Locale.ROOT))
                .filter(entry -> !entry.isEmpty())
                .map(entry -> entry.indexOf(':') < 0 ? "minecraft:" + entry : entry)
                .distinct()
                .toList());
    }
}
