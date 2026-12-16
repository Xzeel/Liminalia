/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.config.GradientDirection;
import id.xzeelarcadia.liminalia.title.Flash;
import id.xzeelarcadia.liminalia.title.Gradient;
import id.xzeelarcadia.liminalia.title.TitleAnimation;
import id.xzeelarcadia.liminalia.title.TitleEcho;
import id.xzeelarcadia.liminalia.util.TextUtil;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EffectsTest {
    @Test
    void gradientInterpolatesAcrossCharacters() {
        Gradient gradient = new Gradient(0x000000, 0xFFFFFF, GradientDirection.HORIZONTAL);
        assertEquals(0x000000, gradient.colorForChar(0, 5));
        assertEquals(0xFFFFFF, gradient.colorForChar(4, 5));
        assertEquals(0x000000, gradient.colorForChar(0, 1));
        assertEquals(0x808080, gradient.colorAt(0.5F));
    }

    @Test
    void flashDecaysAndStops() {
        Flash flash = new Flash(0.5F, 10, 0xFFFFFF);
        assertEquals(0.5F, flash.alphaAt(0.0F));
        assertTrue(flash.alphaAt(5.0F) < flash.alphaAt(1.0F));
        assertEquals(0.0F, flash.alphaAt(10.0F));
        assertEquals(0.0F, flash.alphaAt(-1.0F));
        assertEquals(0.0F, new Flash(0.5F, 0, 0).alphaAt(0.0F));
    }

    @Test
    void echoOnlyAppearsDuringFadeOut() {
        TitleAnimation animation = new TitleAnimation(10, 20, 10);
        TitleEcho echo = new TitleEcho(3, 4.0F);
        assertTrue(echo.layersAt(animation, 5.0F).isEmpty());
        assertTrue(echo.layersAt(animation, 30.0F).isEmpty());
        assertTrue(echo.layersAt(animation, 40.0F).isEmpty());
        List<TitleEcho.Layer> layers = echo.layersAt(animation, 35.0F);
        assertEquals(3, layers.size());
        assertTrue(layers.get(0).alpha() > layers.get(2).alpha());
        assertTrue(layers.get(2).offsetY() < layers.get(0).offsetY());
        assertTrue(layers.get(0).scale() > 1.0F);
    }

    @Test
    void echoHandlesZeroFadeOut() {
        assertTrue(new TitleEcho(2, 4.0F).layersAt(new TitleAnimation(5, 5, 0), 7.0F).isEmpty());
    }

    @Test
    void formatsCounterPlaceholders() {
        assertEquals("Discovered 47", TextUtil.formatCounter("Discovered {count}", 47, 0));
        assertEquals("47 / 65", TextUtil.formatCounter("{count} / {total}", 47, 65));
        assertEquals("47 / ?", TextUtil.formatCounter("{count} / {total}", 47, 0));
    }
}
