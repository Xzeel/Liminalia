/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui;

import id.xzeelarcadia.liminalia.compat.GameCompat;
import id.xzeelarcadia.liminalia.config.ConfigManager;
import id.xzeelarcadia.liminalia.title.TitleManager;
import id.xzeelarcadia.liminalia.ui.model.UiActions;
import id.xzeelarcadia.liminalia.update.UpdateService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

public final class SettingsLauncher {
    private final ConfigManager manager;
    private final UiActions actions;
    private boolean pending;

    public SettingsLauncher(ConfigManager manager, TitleManager titles, UpdateService updates) {
        this.manager = manager;
        this.actions = new MinecraftActions(manager, titles, updates);
    }

    public Screen create(@Nullable Screen parent) {
        return new LiminaliaSettingsScreen(new SettingsSession(parent), manager, actions);
    }

    public void open(Minecraft client) {
        GameCompat.setScreen(client, create(null));
    }

    public void requestOpen() {
        pending = true;
    }

    public void tick(Minecraft client) {
        if (pending) {
            pending = false;
            open(client);
        }
    }
}
