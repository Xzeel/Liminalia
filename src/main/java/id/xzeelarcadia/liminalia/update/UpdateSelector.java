/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.update;

import java.util.List;
import java.util.Optional;

public final class UpdateSelector {
    private static final String LOADER = "fabric";

    private UpdateSelector() {
    }

    public static Optional<ModrinthVersion> newest(List<ModrinthVersion> versions, ReleaseVersion current,
                                                   String minecraftVersion, VersionType minimum) {
        ModrinthVersion best = null;
        ReleaseVersion bestVersion = null;
        for (ModrinthVersion candidate : versions) {
            if (!eligible(candidate, minecraftVersion, minimum)) {
                continue;
            }
            Optional<ReleaseVersion> parsed = ReleaseVersion.parse(candidate.versionNumber());
            if (parsed.isEmpty() || parsed.get().compareTo(current) <= 0) {
                continue;
            }
            if (bestVersion == null || parsed.get().compareTo(bestVersion) > 0) {
                best = candidate;
                bestVersion = parsed.get();
            }
        }
        return Optional.ofNullable(best);
    }

    private static boolean eligible(ModrinthVersion candidate, String minecraftVersion, VersionType minimum) {
        return candidate.type().atLeast(minimum)
                && candidate.loaders().contains(LOADER)
                && candidate.gameVersions().contains(minecraftVersion);
    }
}
