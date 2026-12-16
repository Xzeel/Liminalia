/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.util.ColorUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColorUtilTest {
    @Test
    void parsesHexVariants() {
        assertEquals(0xFF4444, ColorUtil.parseRgb("#ff4444").getAsInt());
        assertEquals(0x00FF00, ColorUtil.parseRgb("0x00ff00").getAsInt());
        assertTrue(ColorUtil.parseRgb("nope").isEmpty());
        assertTrue(ColorUtil.parseRgb("").isEmpty());
    }

    @Test
    void mixesChannels() {
        assertEquals(0x808080, ColorUtil.mix(0x000000, 0xFFFFFF, 0.5F));
        assertEquals(0x123456, ColorUtil.mix(0x123456, 0xFFFFFF, 0.0F));
        assertEquals(0xFFFFFF, ColorUtil.mix(0x123456, 0xFFFFFF, 5.0F));
    }

    @Test
    void readableLiftsDarkColorsAndKeepsHue() {
        int result = ColorUtil.readable(0x330000);
        int red = result >> 16 & 0xFF;
        int green = result >> 8 & 0xFF;
        assertTrue(red >= 0.82F * 255 - 1);
        assertTrue(red > green);
        int black = ColorUtil.readable(0x000000);
        assertTrue((black >> 16 & 0xFF) >= 0xD0);
    }

    @Test
    void readableLeavesBrightColorsNearlyUntouched() {
        assertEquals(0xFFFFFF, ColorUtil.readable(0xFFFFFF));
        int result = ColorUtil.readable(0xFFD700);
        assertTrue((result >> 16 & 0xFF) >= 0xFF - 1);
    }
}
