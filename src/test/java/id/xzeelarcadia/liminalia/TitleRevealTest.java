/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.config.RevealStyle;
import id.xzeelarcadia.liminalia.title.TitleAnimation;
import id.xzeelarcadia.liminalia.title.TitleReveal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TitleRevealTest {
    @Test
    void countsTypingTicksAndVisibleCharacters() {
        assertEquals(12, TitleReveal.typingTicks(12, 1.0F));
        assertEquals(8, TitleReveal.typingTicks(12, 1.5F));
        assertEquals(0, TitleReveal.typingTicks(0, 1.0F));
        assertEquals(0, TitleReveal.visibleChars(0.0F, 1.5F, 12));
        assertEquals(4, TitleReveal.visibleChars(3.0F, 1.5F, 12));
        assertEquals(12, TitleReveal.visibleChars(500.0F, 1.5F, 12));
    }

    @Test
    void typewriterPlanHoldsAfterTyping() {
        TitleAnimation animation = TitleAnimation.plan(RevealStyle.TYPEWRITER, 12, 45, 18, 20, 2.0F, 0);
        assertEquals(0, animation.fadeInTicks());
        assertEquals(55, animation.displayTicks());
        assertEquals(18, animation.fadeOutTicks());
        assertEquals(1.0F, animation.alphaAt(0.0F));
        assertEquals(1.0F, animation.alphaAt(54.0F));
    }

    @Test
    void fadePlanKeepsConfiguredPhases() {
        TitleAnimation animation = TitleAnimation.plan(RevealStyle.FADE, 12, 45, 18, 20, 2.0F, 0);
        assertEquals(new TitleAnimation(12, 45, 18), animation);
    }

    @Test
    void overlayNeverOutlastsTitle() {
        TitleAnimation title = new TitleAnimation(0, 10, 4);
        TitleAnimation overlay = TitleAnimation.overlay(title, 15, 25);
        assertEquals(title.totalTicks(), overlay.totalTicks());
        assertEquals(7, overlay.fadeInTicks());
        assertEquals(7, overlay.fadeOutTicks());
    }

    @Test
    void typingDelayBecomesFadeInForTypewriter() {
        TitleAnimation animation = TitleAnimation.plan(RevealStyle.TYPEWRITER, 12, 45, 18, 20, 2.0F, 14);
        assertEquals(14, animation.fadeInTicks());
        assertEquals(55, animation.displayTicks());
    }
}
