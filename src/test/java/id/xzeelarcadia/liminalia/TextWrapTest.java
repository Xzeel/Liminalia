/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.util.TextWrap;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextWrapTest {
    @Test
    void keepsShortTextOnOneLine() {
        assertEquals(List.of("hello world"), TextWrap.wrap("hello world", 20, String::length));
    }

    @Test
    void wrapsAtWordBoundaries() {
        assertEquals(List.of("hello", "world", "again"), TextWrap.wrap("hello world again", 7, String::length));
        assertEquals(List.of("hello world", "again"), TextWrap.wrap("hello world again", 11, String::length));
    }

    @Test
    void honorsParagraphBreaksAndBlankLines() {
        assertEquals(List.of("one", "", "two"), TextWrap.wrap("one\n\ntwo", 20, String::length));
    }

    @Test
    void hardBreaksWordsWiderThanTheLimit() {
        List<String> lines = TextWrap.wrap("abcdefghij", 4, String::length);
        assertEquals(List.of("abcd", "efgh", "ij"), lines);
    }

    @Test
    void alwaysProgressesWhenLimitIsTiny() {
        List<String> lines = TextWrap.wrap("abc", 0, String::length);
        assertEquals("abc", String.join("", lines));
        assertTrue(lines.size() <= 3);
    }

    @Test
    void emptyTextGivesOneEmptyLine() {
        assertEquals(List.of(""), TextWrap.wrap("", 10, String::length));
    }
}
