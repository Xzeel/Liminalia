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
        assertFalse(session.scrollBy(-1, 20, 5));
        assertTrue(session.scrollBy(1, 20, 5));
        assertEquals(1, session.scroll());
        assertTrue(session.scrollBy(100, 20, 5));
        assertEquals(15, session.scroll());
        assertFalse(session.scrollBy(1, 20, 5));
        session.clampScroll(8, 5);
        assertEquals(3, session.scroll());
        session.clampScroll(2, 5);
        assertEquals(0, session.scroll());
    }

    @Test
    void selectingCategoryResetsScrollAndConfirmation() {
        SettingsSession session = new SettingsSession(null);
        session.scrollBy(3, 20, 5);
        session.armReset();
        assertTrue(session.resetArmed());
        session.select(SettingsCategory.DISCOVERY);
        assertEquals(SettingsCategory.DISCOVERY, session.category());
        assertEquals(0, session.scroll());
        assertFalse(session.resetArmed());
    }
}
