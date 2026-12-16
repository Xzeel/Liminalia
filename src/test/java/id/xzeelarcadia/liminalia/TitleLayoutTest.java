/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.title.TitleLayout;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TitleLayoutTest {
    private static final TitleLayout.Line TITLE = new TitleLayout.Line(100, 9, 2.0F);
    private static final TitleLayout.Line SUBTITLE = new TitleLayout.Line(120, 9, 1.0F);
    private static final TitleLayout.Line BADGE = new TitleLayout.Line(60, 9, 1.0F);

    private static TitleLayout.Lines lines(TitleLayout.Line badge, TitleLayout.Line title, TitleLayout.Line subtitle) {
        return new TitleLayout.Lines(badge, title, subtitle, TitleLayout.Line.NONE);
    }

    @Test
    void placesCounterBelowSubtitle() {
        TitleLayout.Result result = TitleLayout.compute(400, 240, 0.5F, 0.5F,
                new TitleLayout.Lines(TitleLayout.Line.NONE, TITLE, SUBTITLE, new TitleLayout.Line(50, 9, 0.5F)));
        assertTrue(result.counter().centerY() > result.subtitle().centerY());
    }

    @Test
    void stacksBadgeTitleSubtitleAroundAnchor() {
        TitleLayout.Result result = TitleLayout.compute(400, 240, 0.5F, 0.5F, lines(BADGE, TITLE, SUBTITLE));
        assertEquals(200.0F, result.title().centerX());
        assertEquals(120.0F, result.title().centerY());
        assertTrue(result.badge().centerY() < result.title().centerY());
        assertTrue(result.subtitle().centerY() > result.title().centerY());
    }

    @Test
    void omitsAbsentLines() {
        TitleLayout.Result result = TitleLayout.compute(400, 240, 0.5F, 0.5F,
                lines(TitleLayout.Line.NONE, TITLE, TitleLayout.Line.NONE));
        assertNull(result.badge());
        assertNull(result.subtitle());
    }

    @Test
    void shrinksWideTextToFitScreen() {
        TitleLayout.Result result = TitleLayout.compute(100, 200, 0.5F, 0.5F,
                lines(TitleLayout.Line.NONE, new TitleLayout.Line(100, 9, 4.0F), TitleLayout.Line.NONE));
        assertTrue(result.title().scale() * 100 <= 92.01F);
    }

    @Test
    void keepsBlockInsideScreenVertically() {
        TitleLayout.Result top = TitleLayout.compute(400, 240, 0.5F, 0.0F, lines(BADGE, TITLE, SUBTITLE));
        float badgeTop = top.badge().centerY() - 9 * top.badge().scale() / 2.0F;
        assertTrue(badgeTop >= 3.99F);
        TitleLayout.Result bottom = TitleLayout.compute(400, 240, 0.5F, 1.0F, lines(BADGE, TITLE, SUBTITLE));
        float subtitleBottom = bottom.subtitle().centerY() + 9 * bottom.subtitle().scale() / 2.0F;
        assertTrue(subtitleBottom <= 236.01F);
    }

    @Test
    void clampsHorizontalPosition() {
        TitleLayout.Result result = TitleLayout.compute(400, 240, 0.0F, 0.5F,
                lines(TitleLayout.Line.NONE, TITLE, TitleLayout.Line.NONE));
        assertEquals(104.0F, result.title().centerX());
    }
}
