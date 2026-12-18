/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.update;

import java.util.Set;

public record ModrinthVersion(String id, String versionNumber, VersionType type, Set<String> gameVersions,
                              Set<String> loaders) {
}
