/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.update.ModrinthParser;
import id.xzeelarcadia.liminalia.update.ModrinthVersion;
import id.xzeelarcadia.liminalia.update.VersionType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModrinthParserTest {
    @Test
    void parsesVersionsAndIgnoresExtraFields() {
        List<ModrinthVersion> versions = ModrinthParser.parse("""
                [{"id":"AbCd1234","version_number":"1.3.2+26.3","version_type":"release",
                  "game_versions":["26.3"],"loaders":["fabric"],"name":"x","files":[{"primary":true}],"downloads":5},
                 {"id":"Zz9","version_number":"1.4.0-beta.1","version_type":"BETA",
                  "game_versions":["26.2","26.3"],"loaders":["fabric","quilt"]}]
                """);
        assertEquals(2, versions.size());
        assertEquals(new ModrinthVersion("AbCd1234", "1.3.2+26.3", VersionType.RELEASE, Set.of("26.3"), Set.of("fabric")),
                versions.getFirst());
        assertEquals(VersionType.BETA, versions.get(1).type());
        assertEquals(Set.of("26.2", "26.3"), versions.get(1).gameVersions());
    }

    @Test
    void skipsMalformedAndHostileEntries() {
        List<ModrinthVersion> versions = ModrinthParser.parse("""
                [1, null, "text", {},
                 {"id":"a/b","version_number":"1.0.0","version_type":"release"},
                 {"id":"ok1","version_number":"1.0.0 <script>","version_type":"release"},
                 {"id":"ok2","version_number":"1.0.0","version_type":"nightly"},
                 {"id":"ok3","version_number":123,"version_type":"release"},
                 {"id":"good","version_number":"1.0.1","version_type":"alpha","game_versions":"26.3","loaders":[1,"fabric"]}]
                """);
        assertEquals(1, versions.size());
        assertEquals("good", versions.getFirst().id());
        assertTrue(versions.getFirst().gameVersions().isEmpty());
        assertEquals(Set.of("fabric"), versions.getFirst().loaders());
    }

    @Test
    void rejectsDocumentsThatAreNotArrays() {
        assertThrows(RuntimeException.class, () -> ModrinthParser.parse("{\"error\":\"gone\"}"));
        assertThrows(RuntimeException.class, () -> ModrinthParser.parse("not json"));
    }

    @Test
    void emptyArrayGivesNoVersions() {
        assertTrue(ModrinthParser.parse("[]").isEmpty());
    }
}
