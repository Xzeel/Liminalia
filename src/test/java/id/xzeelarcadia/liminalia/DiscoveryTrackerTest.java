/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.discovery.DiscoveryTracker;
import id.xzeelarcadia.liminalia.title.TitleType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscoveryTrackerTest {
    @TempDir
    Path directory;

    @Test
    void persistsAcrossInstances() {
        Path file = directory.resolve("discovery.json");
        DiscoveryTracker first = new DiscoveryTracker(file, DiscoveryTracker.newSaver());
        assertTrue(first.markDiscovered(TitleType.BIOME, "minecraft:plains"));
        assertFalse(first.markDiscovered(TitleType.BIOME, "minecraft:plains"));
        assertTrue(first.markDiscovered(TitleType.DIMENSION, "minecraft:the_nether"));
        first.flush();

        DiscoveryTracker second = new DiscoveryTracker(file, DiscoveryTracker.newSaver());
        second.load();
        assertTrue(second.isDiscovered(TitleType.BIOME, "minecraft:plains"));
        assertTrue(second.isDiscovered(TitleType.DIMENSION, "minecraft:the_nether"));
        assertFalse(second.isDiscovered(TitleType.BIOME, "minecraft:the_nether"));
        second.flush();
    }

    @Test
    void resetClearsPersistedData() {
        Path file = directory.resolve("discovery.json");
        DiscoveryTracker tracker = new DiscoveryTracker(file, DiscoveryTracker.newSaver());
        tracker.markDiscovered(TitleType.BIOME, "minecraft:desert");
        tracker.reset();
        tracker.flush();

        DiscoveryTracker reloaded = new DiscoveryTracker(file, DiscoveryTracker.newSaver());
        reloaded.load();
        assertFalse(reloaded.isDiscovered(TitleType.BIOME, "minecraft:desert"));
        reloaded.flush();
    }

    @Test
    void backsUpCorruptFileAndStartsEmpty() throws IOException {
        Path file = directory.resolve("discovery.json");
        Files.writeString(file, "{ broken");
        DiscoveryTracker tracker = new DiscoveryTracker(file, DiscoveryTracker.newSaver());
        tracker.load();
        assertFalse(tracker.isDiscovered(TitleType.BIOME, "minecraft:plains"));
        assertEquals("{ broken", Files.readString(directory.resolve("discovery.json.bak")));
        tracker.flush();
    }
}
