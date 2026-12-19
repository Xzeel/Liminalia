/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui;

import id.xzeelarcadia.liminalia.ui.model.SettingsCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsSessionTest {
    @Test
    void scrollStaysInsideContent() {
        SettingsSession session = new SettingsSession(null);
        assertNull(session.parent());
        assertFalse(session.scrollBy(-1, 15));
        assertTrue(session.scrollBy(1, 15));
        assertEquals(1, session.scroll());
        assertTrue(session.scrollBy(100, 15));
        assertEquals(15, session.scroll());
        assertFalse(session.scrollBy(1, 15));
        session.clampScroll(3);
        assertEquals(3, session.scroll());
        session.clampScroll(0);
        assertEquals(0, session.scroll());
    }

    @Test
    void selectingCategoryResetsScrollAndConfirmation() {
        SettingsSession session = new SettingsSession(null);
        session.scrollBy(3, 15);
        session.armReset();
        assertTrue(session.resetArmed());
        session.select(SettingsCategory.DISCOVERY);
        assertEquals(SettingsCategory.DISCOVERY, session.category());
        assertEquals(0, session.scroll());
        assertFalse(session.resetArmed());
    }
}
