/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.ui.model.ListBinding;
import id.xzeelarcadia.liminalia.ui.model.NumberSpec;
import id.xzeelarcadia.liminalia.ui.model.Rect;
import id.xzeelarcadia.liminalia.ui.model.SettingsCategory;
import id.xzeelarcadia.liminalia.ui.model.SettingsLayout;
import id.xzeelarcadia.liminalia.ui.model.TextRule;
import id.xzeelarcadia.liminalia.util.TextFit;
import id.xzeelarcadia.liminalia.util.UrlValidator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsModelTest {
    private static final double EPSILON = 1.0E-9;

    @Test
    void numberSpecSnapsAndClamps() {
        NumberSpec scale = NumberSpec.decimal(0.5, 8.0, 0.1, 1);
        assertEquals(1.6, scale.snap(1.6000001), EPSILON);
        assertEquals(8.0, scale.snap(99.0), EPSILON);
        assertEquals(0.5, scale.snap(-3.0), EPSILON);
        assertEquals(1.7, scale.stepped(1.6, 1), EPSILON);
        assertEquals(0.5, scale.stepped(0.5, -1), EPSILON);
        assertEquals("1.6", scale.format(1.6));
        NumberSpec ticks = NumberSpec.whole(0, 400, 5);
        assertEquals(45.0, ticks.stepped(40.0, 1), EPSILON);
        assertEquals("45", ticks.format(45.0));
    }

    @Test
    void numberSpecMapsFractions() {
        NumberSpec spec = NumberSpec.decimal(0.0, 1.0, 0.05, 2);
        assertEquals(0.5, spec.fromFraction(0.5), EPSILON);
        assertEquals(1.0, spec.fromFraction(7.0), EPSILON);
        assertEquals(0.25, spec.fraction(0.25), EPSILON);
        assertEquals(0.0, NumberSpec.whole(3, 3, 1).fraction(3.0), EPSILON);
    }

    @Test
    void urlValidatorAcceptsOnlyPlainHttps() {
        assertTrue(UrlValidator.parse("https://example.com/path?x=1").isPresent());
        assertFalse(UrlValidator.parse("http://example.com").isPresent());
        assertFalse(UrlValidator.parse("javascript:alert(1)").isPresent());
        assertFalse(UrlValidator.parse("file:///etc/passwd").isPresent());
        assertFalse(UrlValidator.parse("https://user:pass@example.com").isPresent());
        assertFalse(UrlValidator.parse("https://exa mple.com").isPresent());
        assertFalse(UrlValidator.parse("https://" + "a".repeat(300) + ".com").isPresent());
        assertFalse(UrlValidator.parse("").isPresent());
        assertEquals("", UrlValidator.clean("http://example.com"));
        assertEquals("https://example.com", UrlValidator.clean("  https://example.com  "));
        assertTrue(UrlValidator.isAcceptable(""));
    }

    @Test
    void textRulesValidateColorsAndLength() {
        TextRule required = TextRule.color(false);
        TextRule optional = TextRule.color(true);
        assertTrue(required.accepts("FFAA00"));
        assertTrue(required.accepts("#ffaa00"));
        assertFalse(required.accepts(""));
        assertFalse(required.accepts("GG0000"));
        assertTrue(optional.accepts(""));
        assertFalse(TextRule.plain(4).accepts("abcde"));
        assertTrue(TextRule.url().accepts(""));
        assertFalse(TextRule.url().accepts("http://example.com"));
    }

    @Test
    void listBindingNormalizesDeduplicatesAndRemoves() {
        List<String> storage = new ArrayList<>();
        ListBinding binding = new ListBinding(() -> storage, updated -> {
            storage.clear();
            storage.addAll(updated);
        });
        assertTrue(binding.add("Plains"));
        assertFalse(binding.add("minecraft:plains"));
        assertFalse(binding.add("bad id!"));
        assertFalse(binding.add("   "));
        assertTrue(binding.add("mod:Jungle/Deep"));
        assertEquals(List.of("minecraft:plains", "mod:jungle/deep"), binding.entries());
        binding.remove("minecraft:plains");
        assertEquals(List.of("mod:jungle/deep"), binding.entries());
        binding.clear();
        assertTrue(binding.entries().isEmpty());
    }

    @Test
    void textFitTruncatesWithEllipsis() {
        assertEquals("hello", TextFit.fit("hello", 30, String::length));
        assertEquals("he...", TextFit.fit("hello world", 5, String::length));
        assertEquals("", TextFit.fit("hello", 2, String::length));
        assertEquals("", TextFit.fit("hello", 0, String::length));
    }

    @Test
    void layoutStaysInsideScreenForCommonSizes() {
        int count = SettingsCategory.values().length;
        int[][] sizes = {{320, 180}, {427, 240}, {480, 270}, {640, 360}, {960, 540}, {1920, 1080}};
        for (int[] size : sizes) {
            SettingsLayout layout = SettingsLayout.compute(size[0], size[1], count, 1);
            Rect screen = new Rect(0, 0, size[0], size[1]);
            assertTrue(contains(screen, layout.panel()));
            assertTrue(layout.rowAreaHeight() >= 1);
            assertTrue(layout.rowTop() + layout.rowAreaHeight() <= layout.content().bottom());
            assertTrue(layout.rowTop() + SettingsLayout.MIN_ROW_HEIGHT <= layout.content().bottom() || size[1] < 220);
            SettingsLayout tall = SettingsLayout.compute(size[0], size[1], count, 3);
            assertEquals(layout.rowTop() + 2 * SettingsLayout.LINE_HEIGHT, tall.rowTop());
            assertTrue(tall.rowAreaHeight() >= 1);
            assertTrue(layout.controlX() > layout.content().x());
            assertTrue(layout.controlX() + layout.controlWidth() <= layout.content().right());
            for (int index = 0; index < count; index++) {
                assertTrue(contains(layout.sidebar(), layout.entry(index)));
            }
            assertTrue(layout.entry(count - 1).bottom() <= layout.resetButton().y() || size[1] < 220);
        }
    }

    private static boolean contains(Rect outer, Rect inner) {
        return inner.x() >= outer.x() && inner.y() >= outer.y()
                && inner.right() <= outer.right() && inner.bottom() <= outer.bottom();
    }
}
