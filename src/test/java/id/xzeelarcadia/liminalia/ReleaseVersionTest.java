/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.update.ReleaseVersion;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReleaseVersionTest {
    private static ReleaseVersion parse(String text) {
        return ReleaseVersion.parse(text).orElseThrow();
    }

    @Test
    void parsesPrefixesBuildMetadataAndPreRelease() {
        assertEquals(List.of(1, 3, 1), parse("1.3.1+26.3").numbers());
        assertEquals(List.of(1, 3, 2), parse("v1.3.2").numbers());
        assertEquals(List.of("beta", "1"), parse("1.4.0-beta.1+26.3").preRelease());
        assertTrue(parse("2.0").preRelease().isEmpty());
    }

    @Test
    void rejectsMalformedAndHostileText() {
        assertFalse(ReleaseVersion.parse("").isPresent());
        assertFalse(ReleaseVersion.parse("latest").isPresent());
        assertFalse(ReleaseVersion.parse("1..2").isPresent());
        assertFalse(ReleaseVersion.parse("1.2.3 ").isPresent());
        assertFalse(ReleaseVersion.parse("1.2.3-").isPresent());
        assertFalse(ReleaseVersion.parse("99999999999999999999.1").isPresent());
        assertFalse(ReleaseVersion.parse("1.2.3\n<b>").isPresent());
    }

    @Test
    void ordersNumericPartsNumerically() {
        assertTrue(parse("1.3.10").compareTo(parse("1.3.9")) > 0);
        assertTrue(parse("1.4.0").compareTo(parse("1.3.99")) > 0);
        assertTrue(parse("2.0").compareTo(parse("1.99.99")) > 0);
    }

    @Test
    void treatsMissingPartsAsZeroAndIgnoresBuildMetadata() {
        assertEquals(0, parse("1.3").compareTo(parse("1.3.0")));
        assertEquals(0, parse("1.3.1+26.3").compareTo(parse("1.3.1+26.2")));
    }

    @Test
    void preReleaseSortsBelowReleaseAndByIdentifier() {
        assertTrue(parse("1.4.0-beta.1").compareTo(parse("1.4.0")) < 0);
        assertTrue(parse("1.4.0").compareTo(parse("1.4.0-rc.1")) > 0);
        assertTrue(parse("1.4.0-beta.2").compareTo(parse("1.4.0-beta.10")) < 0);
        assertTrue(parse("1.4.0-alpha").compareTo(parse("1.4.0-beta")) < 0);
        assertTrue(parse("1.4.0-1").compareTo(parse("1.4.0-alpha")) < 0);
        assertTrue(parse("1.4.0-beta").compareTo(parse("1.4.0-beta.1")) < 0);
        assertTrue(parse("1.4.0-beta.1").compareTo(parse("1.3.9")) > 0);
    }

    @Test
    void numericPreReleaseIdentifiersDoNotOverflow() {
        assertTrue(parse("1.0.0-99999999999999999999999").compareTo(parse("1.0.0-99999999999999999999998")) > 0);
    }
}
