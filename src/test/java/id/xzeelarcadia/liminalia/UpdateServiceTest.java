/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.update.ModrinthVersion;
import id.xzeelarcadia.liminalia.update.UpdateService;
import id.xzeelarcadia.liminalia.update.UpdateStatus;
import id.xzeelarcadia.liminalia.update.VersionType;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdateServiceTest {
    private static final class ScriptedSource implements UpdateService.Source {
        private final List<String> calls = new ArrayList<>();
        private List<ModrinthVersion> versions = List.of();
        private Exception failure;

        @Override
        public List<ModrinthVersion> versions(String slug, String minecraftVersion) throws IOException, InterruptedException {
            calls.add(slug + "@" + minecraftVersion);
            switch (failure) {
                case null -> {
                }
                case IOException exception -> throw exception;
                case InterruptedException exception -> throw exception;
                case RuntimeException exception -> throw exception;
                default -> throw new IllegalStateException(failure);
            }
            return versions;
        }
    }

    private static ModrinthVersion release(String id, String number) {
        return new ModrinthVersion(id, number, VersionType.RELEASE, Set.of("26.3"), Set.of("fabric"));
    }

    private final ScriptedSource source = new ScriptedSource();
    private final AtomicBoolean enabled = new AtomicBoolean(true);

    private UpdateService service(String slug, String current) {
        return new UpdateService(enabled::get, source, slug, current, "26.3");
    }

    @Test
    void startsPending() {
        assertEquals(UpdateStatus.PENDING, service("liminalia", "1.3.1+26.3").status());
    }

    @Test
    void reportsAvailableUpdateWithModrinthLink() {
        source.versions = List.of(release("old", "1.3.1"), release("Ver12345", "1.3.2"));
        UpdateStatus status = service("liminalia", "1.3.1+26.3").check(VersionType.RELEASE);
        assertEquals(new UpdateStatus.Available("1.3.2", "https://modrinth.com/project/liminalia/version/Ver12345",
                VersionType.RELEASE), status);
        assertEquals(List.of("liminalia@26.3"), source.calls);
    }

    @Test
    void reportsCurrentWhenNothingNewer() {
        source.versions = List.of(release("a", "1.3.1"));
        assertEquals(UpdateStatus.CURRENT, service("liminalia", "1.3.1+26.3").check(VersionType.RELEASE));
    }

    @Test
    void disabledNeverTouchesTheNetwork() {
        enabled.set(false);
        UpdateService service = service("liminalia", "1.3.1+26.3");
        assertEquals(UpdateStatus.DISABLED, service.check(VersionType.RELEASE));
        assertEquals(UpdateStatus.DISABLED, service.status());
        service.checkInBackground();
        assertTrue(source.calls.isEmpty());
    }

    @Test
    void statusFollowsTheEnabledToggleLive() {
        source.versions = List.of(release("a", "1.3.2"));
        UpdateService service = service("liminalia", "1.3.1");
        service.check(VersionType.RELEASE);
        enabled.set(false);
        assertEquals(UpdateStatus.DISABLED, service.status());
        enabled.set(true);
        assertInstanceOf(UpdateStatus.Available.class, service.status());
    }

    @Test
    void failuresStaySilentAndAreRetried() {
        source.failure = new IOException("offline");
        UpdateService service = service("liminalia", "1.3.1");
        assertEquals(UpdateStatus.FAILED, service.check(VersionType.RELEASE));
        source.failure = new IllegalStateException("bad json");
        assertEquals(UpdateStatus.FAILED, service.check(VersionType.RELEASE));
        source.failure = null;
        source.versions = List.of(release("a", "1.3.2"));
        assertInstanceOf(UpdateStatus.Available.class, service.check(VersionType.RELEASE));
        assertEquals(3, source.calls.size());
    }

    @Test
    void interruptionFailsAndKeepsTheFlag() {
        source.failure = new InterruptedException("stop");
        try {
            assertEquals(UpdateStatus.FAILED, service("liminalia", "1.3.1").check(VersionType.RELEASE));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            assertTrue(Thread.interrupted());
        }
    }

    @Test
    void resolvedResultsAreCachedPerChannel() {
        source.versions = List.of(release("a", "1.3.2"));
        UpdateService service = service("liminalia", "1.3.1");
        service.check(VersionType.RELEASE);
        service.check(VersionType.RELEASE);
        assertEquals(1, source.calls.size());
        service.check(VersionType.ALPHA);
        assertEquals(2, source.calls.size());
    }

    @Test
    void rejectsUnusableSlugOrVersionWithoutRequest() {
        assertEquals(UpdateStatus.FAILED, service("", "1.3.1").check(VersionType.RELEASE));
        assertEquals(UpdateStatus.FAILED, service("../etc", "1.3.1").check(VersionType.RELEASE));
        assertEquals(UpdateStatus.FAILED, service("a?b=c", "1.3.1").check(VersionType.RELEASE));
        assertEquals(UpdateStatus.FAILED, service("liminalia", "dev").check(VersionType.RELEASE));
        assertTrue(source.calls.isEmpty());
    }

    @Test
    void onlyAvailableAndCurrentCountAsResolved() {
        assertTrue(UpdateStatus.CURRENT.isResolved());
        assertTrue(new UpdateStatus.Available("1", "https://x", VersionType.BETA).isResolved());
        assertFalse(UpdateStatus.PENDING.isResolved());
        assertFalse(UpdateStatus.FAILED.isResolved());
        assertFalse(UpdateStatus.DISABLED.isResolved());
    }
}