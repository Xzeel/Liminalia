/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui;

import id.xzeelarcadia.liminalia.ui.model.SettingsCategory;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

final class SettingsSession {
    private final @Nullable Screen parent;
    private SettingsCategory category = SettingsCategory.GENERAL;
    private int scroll;
    private boolean resetArmed;

    SettingsSession(@Nullable Screen parent) {
        this.parent = parent;
    }

    @Nullable Screen parent() {
        return parent;
    }

    SettingsCategory category() {
        return category;
    }

    int scroll() {
        return scroll;
    }

    boolean resetArmed() {
        return resetArmed;
    }

    void select(SettingsCategory selected) {
        category = selected;
        scroll = 0;
        resetArmed = false;
    }

    void armReset() {
        resetArmed = true;
    }

    void disarmReset() {
        resetArmed = false;
    }

    void clampScroll(int rowCount, int visibleRows) {
        scroll = Math.clamp(scroll, 0, Math.max(0, rowCount - visibleRows));
    }

    boolean scrollBy(int delta, int rowCount, int visibleRows) {
        int before = scroll;
        scroll = Math.clamp((long) scroll + delta, 0, Math.max(0, rowCount - visibleRows));
        return scroll != before;
    }
}
