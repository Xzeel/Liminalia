/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.config.SuppressionAction;
import id.xzeelarcadia.liminalia.config.SuppressionSettings;
import id.xzeelarcadia.liminalia.config.TitleSettings;
import id.xzeelarcadia.liminalia.suppression.SmartSuppression;
import id.xzeelarcadia.liminalia.suppression.SmartSuppression.Snapshot;
import id.xzeelarcadia.liminalia.title.Title;
import id.xzeelarcadia.liminalia.title.TitleAnimation;
import id.xzeelarcadia.liminalia.title.TitleEffects;
import id.xzeelarcadia.liminalia.title.TitleManager;
import id.xzeelarcadia.liminalia.title.TitleType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TitleManagerTest {
    private final SuppressionSettings settings = new SuppressionSettings();
    private final SmartSuppression suppression = new SmartSuppression(() -> settings);
    private final List<Title> shown = new ArrayList<>();
    private final TitleManager manager = new TitleManager(shown::add, suppression);
    private long tick;

    private static Title title(TitleType type, String id, int ticks) {
        return new Title(type, id, id, "", 0xFFFFFF, true, true, "", "", 1.0F, 1.0F,
                new TitleSettings(), new TitleAnimation(0, ticks, 0), null, TitleEffects.NONE);
    }

    private void idle(boolean guiOpen) {
        suppression.update(new Snapshot(guiOpen, 20.0F, 20.0F), ++tick);
    }

    @Test
    void showsImmediatelyWhenNotSuppressed() {
        idle(false);
        manager.submit(title(TitleType.BIOME, "a", 10));
        assertEquals(1, shown.size());
        assertEquals("a", manager.current().id());
    }

    @Test
    void queuesWhileSuppressedAndShowsAfterwards() {
        idle(true);
        manager.submit(title(TitleType.BIOME, "a", 10));
        manager.tick();
        assertEquals(0, shown.size());
        idle(false);
        manager.tick();
        assertEquals(1, shown.size());
    }

    @Test
    void skipDropsSuppressedTitles() {
        settings.action = SuppressionAction.SKIP;
        idle(true);
        manager.submit(title(TitleType.BIOME, "a", 10));
        idle(false);
        manager.tick();
        assertEquals(0, shown.size());
    }

    @Test
    void queuedTitlesExpire() {
        settings.queueTimeoutTicks = 5;
        idle(true);
        manager.submit(title(TitleType.BIOME, "a", 10));
        for (int index = 0; index < 10; index++) {
            manager.tick();
        }
        idle(false);
        manager.tick();
        assertEquals(0, shown.size());
    }

    @Test
    void newerBiomeReplacesQueuedBiomeAndDimensionWins() {
        idle(true);
        manager.submit(title(TitleType.BIOME, "a", 10));
        manager.submit(title(TitleType.BIOME, "b", 10));
        manager.submit(title(TitleType.DIMENSION, "d", 10));
        idle(false);
        manager.tick();
        assertEquals("d", manager.current().id());
        assertEquals(1, shown.size());
    }

    @Test
    void biomeWaitsBehindActiveDimensionTitle() {
        idle(false);
        manager.submit(title(TitleType.DIMENSION, "d", 3));
        manager.submit(title(TitleType.BIOME, "b", 3));
        assertEquals("d", manager.current().id());
        for (int index = 0; index < 3; index++) {
            manager.tick();
        }
        assertEquals("b", manager.current().id());
    }

    @Test
    void replayRepeatsLastTitleIgnoringSuppression() {
        assertFalse(manager.replay());
        idle(false);
        manager.submit(title(TitleType.BIOME, "a", 2));
        manager.tick();
        manager.tick();
        assertNull(manager.current());
        idle(true);
        assertTrue(manager.replay());
        assertEquals("a", manager.current().id());
        assertEquals(2, shown.size());
        assertFalse(shown.get(1).tracked());
        assertEquals(0, manager.age());
    }
}
