/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.integration;

import com.terraformersmc.modmenu.api.UpdateChannel;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import id.xzeelarcadia.liminalia.update.UpdateBootstrap;
import id.xzeelarcadia.liminalia.update.UpdateService;
import id.xzeelarcadia.liminalia.update.UpdateStatus;
import id.xzeelarcadia.liminalia.update.VersionType;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.Optional;

final class ModMenuUpdateChecker implements UpdateChecker {
    private static final Duration STARTUP_WAIT = Duration.ofSeconds(30);

    @NullMarked
    @Override
    public @Nullable UpdateInfo checkForUpdates() {
        Optional<UpdateService> service = UpdateBootstrap.await(STARTUP_WAIT);
        if (service.isEmpty()) {
            return null;
        }
        UpdateStatus status = service.get().check(minimum(UpdateChannel.getUserPreference()));
        if (status instanceof UpdateStatus.Available(var version, var url, var type)) {
            return new ModMenuUpdateInfo(version, url, channel(type));
        }
        return null;
    }

    private static VersionType minimum(UpdateChannel preference) {
        return switch (preference) {
            case ALPHA -> VersionType.ALPHA;
            case BETA -> VersionType.BETA;
            case RELEASE -> VersionType.RELEASE;
        };
    }

    private static UpdateChannel channel(VersionType type) {
        return switch (type) {
            case ALPHA -> UpdateChannel.ALPHA;
            case BETA -> UpdateChannel.BETA;
            case RELEASE -> UpdateChannel.RELEASE;
        };
    }
}
