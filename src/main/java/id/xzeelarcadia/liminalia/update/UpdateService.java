/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.update;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;

public final class UpdateService {
    @FunctionalInterface
    public interface Source {
        List<ModrinthVersion> versions(String slug, String minecraftVersion) throws IOException, InterruptedException;
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("Liminalia/Update Checker");
    private static final Pattern SLUG = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final String PAGE = "https://modrinth.com/project/%s/version/%s";

    private final BooleanSupplier enabled;
    private final Source source;
    private final String slug;
    private final String currentVersion;
    private final String minecraftVersion;
    private final Object lock = new Object();
    private volatile UpdateStatus status = UpdateStatus.PENDING;
    private VersionType checkedFor;

    public UpdateService(BooleanSupplier enabled, Source source, String slug, String currentVersion,
                         String minecraftVersion) {
        this.enabled = enabled;
        this.source = source;
        this.slug = slug;
        this.currentVersion = currentVersion;
        this.minecraftVersion = minecraftVersion;
    }

    public UpdateStatus status() {
        return enabled.getAsBoolean() ? status : UpdateStatus.DISABLED;
    }

    public UpdateStatus check(VersionType minimum) {
        if (!enabled.getAsBoolean()) {
            return UpdateStatus.DISABLED;
        }
        synchronized (lock) {
            if (status.isResolved() && checkedFor == minimum) {
                return status;
            }
            status = fetch(minimum);
            checkedFor = minimum;
            return status;
        }
    }

    public void checkInBackground() {
        if (enabled.getAsBoolean()) {
            Thread.ofPlatform().daemon().name("Liminalia/Update Checker").start(() -> check(VersionType.RELEASE));
        }
    }

    private UpdateStatus fetch(VersionType minimum) {
        Optional<ReleaseVersion> current = ReleaseVersion.parse(currentVersion);
        if (!SLUG.matcher(slug).matches() || current.isEmpty()) {
            LOGGER.debug("Update check skipped: slug '{}' or version '{}' is not usable", slug, currentVersion);
            return UpdateStatus.FAILED;
        }
        try {
            return UpdateSelector.newest(source.versions(slug, minecraftVersion), current.get(), minecraftVersion, minimum)
                    .<UpdateStatus>map(version -> new UpdateStatus.Available(version.versionNumber(),
                            PAGE.formatted(slug, version.id()), version.type()))
                    .orElse(UpdateStatus.CURRENT);
        } catch (IOException | RuntimeException exception) {
            LOGGER.debug("Update check failed", exception);
            return UpdateStatus.FAILED;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return UpdateStatus.FAILED;
        }
    }
}
