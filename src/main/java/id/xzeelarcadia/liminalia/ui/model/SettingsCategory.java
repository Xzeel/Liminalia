/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import java.util.Locale;

public enum SettingsCategory {
    GENERAL,
    BIOME,
    DIMENSION,
    VISUAL_FX,
    DISCOVERY,
    SUPPRESSION,
    BLACKLIST,
    KEYBINDS,
    PROFILES,
    HELP;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String labelKey() {
        return "liminalia.config.category." + id();
    }

    public String descriptionKey() {
        return "liminalia.config.category." + id() + ".desc";
    }
}
