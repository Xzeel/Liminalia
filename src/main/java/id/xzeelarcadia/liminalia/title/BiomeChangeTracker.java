/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import java.util.HashMap;
import java.util.Map;

public final class BiomeChangeTracker {
    private final Map<String, Long> announcedAt = new HashMap<>();
    private String committed;
    private String candidate;
    private long candidateSince;
    private long lastAnnouncement;
    private boolean announced;
    private boolean silentFirst;

    public void reset(boolean announceFirst) {
        announcedAt.clear();
        committed = null;
        candidate = null;
        announced = false;
        silentFirst = !announceFirst;
    }

    public boolean observe(String biome, long tick, Timing timing) {
        if (biome.equals(committed)) {
            candidate = null;
            return false;
        }
        if (!biome.equals(candidate)) {
            candidate = biome;
            candidateSince = tick;
        }
        if (tick - candidateSince < timing.stabilityTicks()) {
            return false;
        }
        if (announced && tick - lastAnnouncement < timing.cooldownTicks()) {
            return false;
        }
        committed = biome;
        candidate = null;
        if (silentFirst) {
            silentFirst = false;
            announcedAt.put(biome, tick);
            return false;
        }
        Long previous = announcedAt.get(biome);
        if (previous != null && tick - previous < timing.repeatCooldownTicks()) {
            return false;
        }
        announcedAt.put(biome, tick);
        lastAnnouncement = tick;
        announced = true;
        return true;
    }

    public record Timing(int stabilityTicks, int cooldownTicks, int repeatCooldownTicks) {
    }
}
