/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.update;

import id.xzeelarcadia.liminalia.LiminaliaClient;
import id.xzeelarcadia.liminalia.util.ModInfo;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.metadata.CustomValue;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BooleanSupplier;

public final class UpdateBootstrap {
    private static final String MOD_MENU_ID = "modmenu";
    private static final String SLUG_KEY = "modrinth";
    private static final String PROJECT_URL = "https://github.com/Xzeel/Liminaliaa";
    private static final CompletableFuture<UpdateService> SERVICE = new CompletableFuture<>();

    private UpdateBootstrap() {
    }

    public static UpdateService create(BooleanSupplier enabled) {
        String modVersion = ModInfo.version(LiminaliaClient.MOD_ID);
        String minecraftVersion = ModInfo.version("minecraft");
        ModrinthHttpSource source = new ModrinthHttpSource(ModrinthHttpSource.API_V2,
                "Xzeel/Liminalia/" + modVersion + " (" + PROJECT_URL + ")");
        UpdateService service = new UpdateService(enabled, source, slug(), modVersion, minecraftVersion);
        SERVICE.complete(service);
        return service;
    }

    public static Optional<UpdateService> await(Duration timeout) {
        try {
            return Optional.of(SERVICE.get(timeout.toMillis(), TimeUnit.MILLISECONDS));
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (ExecutionException | TimeoutException _) {
            return Optional.empty();
        }
    }

    public static void startFallback(UpdateService service) {
        if (!FabricLoader.getInstance().isModLoaded(MOD_MENU_ID)) {
            service.checkInBackground();
        }
    }

    private static String slug() {
        return FabricLoader.getInstance().getModContainer(LiminaliaClient.MOD_ID)
                .map(container -> container.getMetadata().getCustomValue(LiminaliaClient.MOD_ID))
                .filter(root -> root.getType() == CustomValue.CvType.OBJECT)
                .map(root -> root.getAsObject().get(SLUG_KEY))
                .filter(value -> value.getType() == CustomValue.CvType.STRING)
                .map(CustomValue::getAsString)
                .orElse("");
    }
}
