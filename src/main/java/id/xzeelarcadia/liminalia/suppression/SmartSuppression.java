/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.suppression;

import id.xzeelarcadia.liminalia.config.SuppressionAction;
import id.xzeelarcadia.liminalia.config.SuppressionSettings;

import java.util.function.Supplier;

public final class SmartSuppression {
    public enum Reason {
        NONE,
        COMBAT,
        LOW_HEALTH,
        GUI
    }

    public record Snapshot(boolean guiOpen, float health, float maxHealth) {
    }

    private static final long NEVER = Long.MIN_VALUE / 2;

    private final Supplier<SuppressionSettings> settings;
    private long now;
    private long lastCombat = NEVER;
    private float previousHealth = Float.NaN;
    private Snapshot snapshot = new Snapshot(false, 1.0F, 1.0F);

    public SmartSuppression(Supplier<SuppressionSettings> settings) {
        this.settings = settings;
    }

    public void update(Snapshot current, long tick) {
        now = tick;
        snapshot = current;
        if (!Float.isNaN(previousHealth) && current.health() < previousHealth) {
            lastCombat = tick;
        }
        previousHealth = current.health();
    }

    public void markCombat() {
        lastCombat = now;
    }

    public void reset() {
        lastCombat = NEVER;
        previousHealth = Float.NaN;
        snapshot = new Snapshot(false, 1.0F, 1.0F);
    }

    public Reason reason() {
        SuppressionSettings current = settings.get();
        if (!current.enabled) {
            return Reason.NONE;
        }
        if (current.suppressWhenGuiOpen && snapshot.guiOpen()) {
            return Reason.GUI;
        }
        if (current.suppressInCombat && now - lastCombat < current.combatCooldownTicks) {
            return Reason.COMBAT;
        }
        if (current.suppressLowHealth && snapshot.maxHealth() > 0.0F
                && snapshot.health() / snapshot.maxHealth() < current.lowHealthThreshold) {
            return Reason.LOW_HEALTH;
        }
        return Reason.NONE;
    }

    public SuppressionAction action() {
        return settings.get().action;
    }

    public int queueTimeoutTicks() {
        return settings.get().queueTimeoutTicks;
    }
}
