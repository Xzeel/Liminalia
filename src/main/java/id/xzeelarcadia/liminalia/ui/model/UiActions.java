/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import id.xzeelarcadia.liminalia.update.UpdateStatus;

public interface UiActions {
    void openUrl(String url);

    void copyToClipboard(String text);

    void replayLastTitle();

    String debugInfo();

    String modVersion();

    String minecraftVersion();

    UpdateStatus updateStatus();
}
