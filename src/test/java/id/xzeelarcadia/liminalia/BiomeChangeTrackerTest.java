/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.title.BiomeChangeTracker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BiomeChangeTrackerTest {
    private static final BiomeChangeTracker.Timing TIMING = new BiomeChangeTracker.Timing(10, 60, 200);

    @Test
    void announcesOnlyAfterStability() {
        BiomeChangeTracker tracker = new BiomeChangeTracker();
        tracker.reset(true);
        assertFalse(tracker.observe("a", 0, TIMING));
        assertFalse(tracker.observe("a", 9, TIMING));
        assertTrue(tracker.observe("a", 10, TIMING));
        assertFalse(tracker.observe("a", 500, TIMING));
    }

    @Test
    void honoursCooldownAndSuppressesPingPong() {
        BiomeChangeTracker tracker = new BiomeChangeTracker();
        tracker.reset(true);
        tracker.observe("a", 0, TIMING);
        assertTrue(tracker.observe("a", 10, TIMING));
        assertFalse(tracker.observe("b", 20, TIMING));
        assertFalse(tracker.observe("b", 69, TIMING));
        assertTrue(tracker.observe("b", 70, TIMING));
        tracker.observe("a", 130, TIMING);
        assertFalse(tracker.observe("a", 140, TIMING));
        tracker.observe("b", 300, TIMING);
        assertTrue(tracker.observe("b", 310, TIMING));
    }

    @Test
    void canSkipFirstBiome() {
        BiomeChangeTracker tracker = new BiomeChangeTracker();
        tracker.reset(false);
        tracker.observe("a", 0, TIMING);
        assertFalse(tracker.observe("a", 10, TIMING));
        tracker.observe("b", 20, TIMING);
        assertTrue(tracker.observe("b", 30, TIMING));
    }
}
