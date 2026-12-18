/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import id.xzeelarcadia.liminalia.config.LiminaliaConfig;
import id.xzeelarcadia.liminalia.config.TitleSettings;

public final class DebugInfo {
    private DebugInfo() {
    }

    public static String build(String modVersion, String minecraftVersion, String loaderVersion,
                               String javaVersion, LiminaliaConfig config) {
        return String.join("\n",
                "Liminalia " + modVersion,
                "Minecraft " + minecraftVersion,
                "Fabric Loader " + loaderVersion,
                "Java " + javaVersion,
                "enabled=" + config.general.enabled + " update_checker=" + config.general.updateCheckerEnabled,
                "biome: " + summary(config.biomeTitle),
                "dimension: " + summary(config.dimensionTitle),
                "discovery=" + config.discovery.enabled + " counter=" + config.discovery.explorationCounter,
                "suppression=" + config.smartSuppression.enabled + " action=" + config.smartSuppression.action,
                "blacklist: biomes=" + config.blacklist.biomes.size()
                        + " dimensions=" + config.blacklist.dimensions.size());
    }

    private static String summary(TitleSettings settings) {
        return "enabled=" + settings.enabled
                + " reveal=" + settings.revealStyle
                + " slide=" + settings.slideDirection
                + " adaptive=" + settings.adaptiveColor
                + " gradient=" + settings.gradientEnabled
                + " echo=" + settings.titleEcho
                + " particles=" + settings.accentParticles;
    }
}
