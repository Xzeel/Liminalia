/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.config.SlideDirection;
import id.xzeelarcadia.liminalia.config.SlideEasing;
import id.xzeelarcadia.liminalia.title.Slide;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlideTest {
    @Test
    void startsOffsetAndEndsAtRest() {
        Slide slide = new Slide(SlideDirection.LEFT, 0.5F, 10, SlideEasing.LINEAR);
        assertEquals(-200.0F, slide.offsetAt(0.0F, 400, 200).x());
        assertEquals(-100.0F, slide.offsetAt(5.0F, 400, 200).x());
        assertTrue(Math.abs(slide.offsetAt(10.0F, 400, 200).x()) < 0.001F);
        assertTrue(Math.abs(slide.offsetAt(50.0F, 400, 200).x()) < 0.001F);
    }

    @Test
    void usesTheAxisOfTheDirection() {
        assertEquals(100.0F, new Slide(SlideDirection.BOTTOM, 0.5F, 10, SlideEasing.LINEAR).offsetAt(0.0F, 400, 200).y());
        assertEquals(-100.0F, new Slide(SlideDirection.TOP, 0.5F, 10, SlideEasing.LINEAR).offsetAt(0.0F, 400, 200).y());
        assertEquals(200.0F, new Slide(SlideDirection.RIGHT, 0.5F, 10, SlideEasing.LINEAR).offsetAt(0.0F, 400, 200).x());
        assertEquals(0.0F, new Slide(SlideDirection.RIGHT, 0.5F, 10, SlideEasing.LINEAR).offsetAt(0.0F, 400, 200).y());
    }

    @Test
    void inactiveSlideNeverMoves() {
        assertFalse(Slide.NONE.active());
        assertEquals(0.0F, Slide.NONE.offsetAt(0.0F, 400, 200).x());
        assertFalse(new Slide(SlideDirection.LEFT, 0.0F, 10, SlideEasing.LINEAR).active());
        assertFalse(new Slide(SlideDirection.LEFT, 0.5F, 0, SlideEasing.LINEAR).active());
    }

    @Test
    void easeOutMovesFasterThanLinearEarly() {
        float eased = SlideEasing.EASE_OUT.apply(0.25F);
        assertTrue(eased > 0.25F);
        assertEquals(0.0F, SlideEasing.EASE_IN_OUT.apply(-1.0F));
        assertEquals(1.0F, SlideEasing.EASE_IN_OUT.apply(2.0F));
    }

    @Test
    void randomResolvesToConcreteDirection() {
        RandomGenerator random = new Random(7);
        for (int index = 0; index < 50; index++) {
            SlideDirection resolved = SlideDirection.RANDOM.resolve(random);
            assertTrue(resolved != SlideDirection.RANDOM && resolved != SlideDirection.NONE);
        }
        assertEquals(SlideDirection.NONE, SlideDirection.NONE.resolve(random));
    }
}
