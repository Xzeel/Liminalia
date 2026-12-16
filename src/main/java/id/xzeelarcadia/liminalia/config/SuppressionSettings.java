/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

public final class SuppressionSettings {
    public boolean enabled = true;
    public boolean suppressInCombat = true;
    public int combatCooldownTicks = 40;
    public boolean suppressLowHealth = true;
    public float lowHealthThreshold = 0.3F;
    public boolean suppressWhenGuiOpen = true;
    public SuppressionAction action = SuppressionAction.QUEUE;
    public int queueTimeoutTicks = 600;

    void sanitize() {
        combatCooldownTicks = Math.clamp(combatCooldownTicks, 0, 1200);
        lowHealthThreshold = TitleSettings.finite(lowHealthThreshold, 0.0F, 1.0F, 0.3F);
        action = action == null ? SuppressionAction.QUEUE : action;
        queueTimeoutTicks = Math.clamp(queueTimeoutTicks, 0, 12000);
    }
}
