/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.config.SuppressionSettings;
import id.xzeelarcadia.liminalia.suppression.SmartSuppression;
import id.xzeelarcadia.liminalia.suppression.SmartSuppression.Reason;
import id.xzeelarcadia.liminalia.suppression.SmartSuppression.Snapshot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SmartSuppressionTest {
    private final SuppressionSettings settings = new SuppressionSettings();
    private final SmartSuppression suppression = new SmartSuppression(() -> settings);

    @Test
    void allowsTitlesWhenIdle() {
        suppression.update(new Snapshot(false, 20.0F, 20.0F), 1);
        assertEquals(Reason.NONE, suppression.reason());
    }

    @Test
    void suppressesWhileGuiIsOpen() {
        suppression.update(new Snapshot(true, 20.0F, 20.0F), 1);
        assertEquals(Reason.GUI, suppression.reason());
        settings.suppressWhenGuiOpen = false;
        assertEquals(Reason.NONE, suppression.reason());
    }

    @Test
    void damageStartsCombatCooldown() {
        suppression.update(new Snapshot(false, 20.0F, 20.0F), 1);
        suppression.update(new Snapshot(false, 18.0F, 20.0F), 2);
        assertEquals(Reason.COMBAT, suppression.reason());
        suppression.update(new Snapshot(false, 18.0F, 20.0F), 41);
        assertEquals(Reason.COMBAT, suppression.reason());
        suppression.update(new Snapshot(false, 18.0F, 20.0F), 42);
        assertEquals(Reason.NONE, suppression.reason());
    }

    @Test
    void healingDoesNotCountAsCombat() {
        suppression.update(new Snapshot(false, 10.0F, 20.0F), 1);
        suppression.update(new Snapshot(false, 12.0F, 20.0F), 2);
        assertEquals(Reason.NONE, suppression.reason());
    }

    @Test
    void dealingDamageStartsCombatCooldown() {
        suppression.update(new Snapshot(false, 20.0F, 20.0F), 100);
        suppression.markCombat();
        assertEquals(Reason.COMBAT, suppression.reason());
        suppression.update(new Snapshot(false, 20.0F, 20.0F), 140);
        assertEquals(Reason.NONE, suppression.reason());
    }

    @Test
    void suppressesBelowHealthThreshold() {
        suppression.update(new Snapshot(false, 5.0F, 20.0F), 1);
        assertEquals(Reason.LOW_HEALTH, suppression.reason());
        suppression.update(new Snapshot(false, 6.0F, 20.0F), 2);
        assertEquals(Reason.NONE, suppression.reason());
    }

    @Test
    void masterSwitchDisablesEverything() {
        suppression.update(new Snapshot(true, 1.0F, 20.0F), 1);
        settings.enabled = false;
        assertEquals(Reason.NONE, suppression.reason());
    }

    @Test
    void resetClearsCombatState() {
        suppression.update(new Snapshot(false, 20.0F, 20.0F), 1);
        suppression.markCombat();
        suppression.reset();
        suppression.update(new Snapshot(false, 20.0F, 20.0F), 2);
        assertEquals(Reason.NONE, suppression.reason());
    }
}
