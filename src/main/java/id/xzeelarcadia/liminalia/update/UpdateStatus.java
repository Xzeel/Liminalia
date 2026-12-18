/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.update;

public sealed interface UpdateStatus {
    UpdateStatus PENDING = new Pending();
    UpdateStatus CURRENT = new Current();
    UpdateStatus DISABLED = new Disabled();
    UpdateStatus FAILED = new Failed();

    default boolean isResolved() {
        return this instanceof Current || this instanceof Available;
    }

    record Pending() implements UpdateStatus {
    }

    record Current() implements UpdateStatus {
    }

    record Disabled() implements UpdateStatus {
    }

    record Failed() implements UpdateStatus {
    }

    record Available(String version, String url, VersionType type) implements UpdateStatus {
    }
}
