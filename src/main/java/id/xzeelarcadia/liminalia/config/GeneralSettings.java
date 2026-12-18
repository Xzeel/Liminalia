/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

public final class GeneralSettings {
    public boolean enabled = true;
    public boolean showOnWorldJoin = true;
    public boolean updateCheckerEnabled = true;
    public int biomeStabilityTicks = 10;
    public int biomeCooldownTicks = 60;
    public int biomeRepeatCooldownTicks = 200;

    void sanitize() {
        biomeStabilityTicks = Math.clamp(biomeStabilityTicks, 0, 200);
        biomeCooldownTicks = Math.clamp(biomeCooldownTicks, 0, 1200);
        biomeRepeatCooldownTicks = Math.clamp(biomeRepeatCooldownTicks, 0, 12000);
    }
}
