/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.update.ModrinthVersion;
import id.xzeelarcadia.liminalia.update.ReleaseVersion;
import id.xzeelarcadia.liminalia.update.UpdateSelector;
import id.xzeelarcadia.liminalia.update.VersionType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class UpdateSelectorTest {
    private static final ReleaseVersion CURRENT = ReleaseVersion.parse("1.3.1+26.3").orElseThrow();

    private static ModrinthVersion version(String id, String number, VersionType type, String game, String loader) {
        return new ModrinthVersion(id, number, type, Set.of(game), Set.of(loader));
    }

    private static ModrinthVersion release(String id, String number) {
        return version(id, number, VersionType.RELEASE, "26.3", "fabric");
    }

    private static Optional<ModrinthVersion> pick(List<ModrinthVersion> versions, VersionType minimum) {
        return UpdateSelector.newest(versions, CURRENT, "26.3", minimum);
    }

    @Test
    void picksHighestVersionNotNewestListed() {
        List<ModrinthVersion> versions = List.of(release("a", "1.3.2"), release("b", "1.4.0"), release("c", "1.3.9"));
        assertEquals("b", pick(versions, VersionType.RELEASE).orElseThrow().id());
    }

    @Test
    void ignoresSameOrOlderVersions() {
        List<ModrinthVersion> versions = List.of(release("a", "1.3.1+26.3"), release("b", "1.3.0"), release("c", "1.2.9"));
        assertFalse(pick(versions, VersionType.RELEASE).isPresent());
    }

    @Test
    void respectsMinimumStability() {
        List<ModrinthVersion> versions = List.of(
                version("a", "1.4.0-beta.1", VersionType.BETA, "26.3", "fabric"),
                version("b", "1.5.0-alpha.1", VersionType.ALPHA, "26.3", "fabric"));
        assertFalse(pick(versions, VersionType.RELEASE).isPresent());
        assertEquals("a", pick(versions, VersionType.BETA).orElseThrow().id());
        assertEquals("b", pick(versions, VersionType.ALPHA).orElseThrow().id());
    }

    @Test
    void ignoresOtherGameVersionsAndLoaders() {
        List<ModrinthVersion> versions = List.of(
                version("a", "1.4.0", VersionType.RELEASE, "26.2", "fabric"),
                version("b", "1.4.0", VersionType.RELEASE, "26.3", "quilt"));
        assertFalse(pick(versions, VersionType.RELEASE).isPresent());
    }

    @Test
    void skipsUnparsableVersionNumbers() {
        List<ModrinthVersion> versions = List.of(release("a", "nightly"), release("b", "1.3.2"));
        assertEquals("b", pick(versions, VersionType.RELEASE).orElseThrow().id());
    }

    @Test
    void emptyListGivesNothing() {
        assertFalse(pick(List.of(), VersionType.ALPHA).isPresent());
    }
}
