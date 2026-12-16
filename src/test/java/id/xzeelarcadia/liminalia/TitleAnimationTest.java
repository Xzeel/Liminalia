/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.title.TitleAnimation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TitleAnimationTest {
    @Test
    void followsFadeHoldFadeCurve() {
        TitleAnimation animation = new TitleAnimation(10, 20, 10);
        assertEquals(40, animation.totalTicks());
        assertEquals(0.0F, animation.alphaAt(0.0F));
        assertEquals(0.5F, animation.alphaAt(5.0F));
        assertEquals(1.0F, animation.alphaAt(15.0F));
        assertEquals(0.5F, animation.alphaAt(35.0F));
        assertEquals(0.0F, animation.alphaAt(40.0F));
    }

    @Test
    void toleratesZeroLengthPhases() {
        TitleAnimation animation = new TitleAnimation(0, 5, 0);
        assertEquals(1.0F, animation.alphaAt(0.0F));
        assertEquals(0.0F, animation.alphaAt(5.0F));
    }
}
