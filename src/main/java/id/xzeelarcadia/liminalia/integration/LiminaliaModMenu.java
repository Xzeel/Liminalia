/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.UpdateChecker;
import id.xzeelarcadia.liminalia.LiminaliaClient;
import org.jspecify.annotations.NullMarked;

public final class LiminaliaModMenu implements ModMenuApi {
    @NullMarked
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> LiminaliaClient.settings().create(parent);
    }

    @NullMarked
    @Override
    public UpdateChecker getUpdateChecker() {
        return new ModMenuUpdateChecker();
    }
}
