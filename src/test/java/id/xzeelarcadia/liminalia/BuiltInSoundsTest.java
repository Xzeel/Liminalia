/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import id.xzeelarcadia.liminalia.title.TitleType;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuiltInSoundsTest {
    private static final String ROOT = "/assets/liminalia/";

    @Test
    void everyTitleTypeHasABundledOggFile() throws IOException {
        JsonObject sounds;
        try (InputStream stream = BuiltInSoundsTest.class.getResourceAsStream(ROOT + "sounds.json")) {
            assertNotNull(stream);
            Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            sounds = JsonParser.parseReader(reader).getAsJsonObject();
        }
        for (TitleType type : TitleType.values()) {
            assertTrue(sounds.has(type.key()));
            for (JsonElement entry : sounds.getAsJsonObject(type.key()).getAsJsonArray("sounds")) {
                String name = entry.getAsJsonObject().get("name").getAsString();
                assertEquals("liminalia:" + type.key(), name);
                assertEquals("OggS", header(ROOT + "sounds/" + name.substring("liminalia:".length()) + ".ogg"));
            }
        }
    }

    private static String header(String path) throws IOException {
        try (InputStream stream = BuiltInSoundsTest.class.getResourceAsStream(path)) {
            assertNotNull(stream);
            return new String(stream.readNBytes(4), StandardCharsets.US_ASCII);
        }
    }
}
