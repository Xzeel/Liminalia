/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.config.ParticleStyle;
import id.xzeelarcadia.liminalia.effect.AccentParticleHandler;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccentParticleHandlerTest {
    @Test
    void capsBurstSizeAndExpires() {
        AccentParticleHandler handler = new AccentParticleHandler(new Random(7));
        handler.burst(100, 50, 40, 8, 0xFFFFFF, 1000, ParticleStyle.SPARKLE);
        assertEquals(64, handler.size());
        for (int tick = 0; tick < 38; tick++) {
            handler.tick();
        }
        assertEquals(0, handler.size());
    }

    @Test
    void negativeCountSpawnsNothing() {
        AccentParticleHandler handler = new AccentParticleHandler(new Random(1));
        handler.burst(0, 0, 1, 1, 0, -5, ParticleStyle.DOT);
        assertEquals(0, handler.size());
    }

    @Test
    void emitsFadingParticlesNearOrigin() {
        AccentParticleHandler handler = new AccentParticleHandler(new Random(3));
        handler.burst(100, 50, 10, 5, 0xABCDEF, 8, ParticleStyle.EMBER);
        AtomicInteger visible = new AtomicInteger();
        handler.forEachVisible(0.0F, (x, y, alpha, rgb, style) -> {
            visible.incrementAndGet();
            assertTrue(alpha > 0.99F);
            assertTrue(Math.abs(x - 100) <= 12);
            assertTrue(y <= 56);
            assertEquals(0xABCDEF, rgb);
            assertEquals(ParticleStyle.EMBER, style);
        });
        assertEquals(8, visible.get());
        handler.clear();
        assertEquals(0, handler.size());
    }
}
