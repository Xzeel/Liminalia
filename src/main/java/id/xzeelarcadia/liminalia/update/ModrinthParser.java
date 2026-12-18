/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.update;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

public final class ModrinthParser {
    private static final Pattern VERSION_NUMBER = Pattern.compile("[A-Za-z0-9._+-]{1,40}");
    private static final Pattern VERSION_ID = Pattern.compile("[A-Za-z0-9]{1,32}");
    private static final int MAX_LIST = 256;

    private ModrinthParser() {
    }

    public static List<ModrinthVersion> parse(String json) {
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        List<ModrinthVersion> versions = new ArrayList<>();
        for (JsonElement element : array) {
            if (element.isJsonObject()) {
                entry(element.getAsJsonObject()).ifPresent(versions::add);
            }
        }
        return List.copyOf(versions);
    }

    private static Optional<ModrinthVersion> entry(JsonObject object) {
        Optional<String> id = text(object, "id").filter(value -> VERSION_ID.matcher(value).matches());
        Optional<String> number = text(object, "version_number").filter(value -> VERSION_NUMBER.matcher(value).matches());
        Optional<VersionType> type = text(object, "version_type").flatMap(VersionType::fromApi);
        if (id.isEmpty() || number.isEmpty() || type.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new ModrinthVersion(id.get(), number.get(), type.get(),
                strings(object, "game_versions"), strings(object, "loaders")));
    }

    private static Optional<String> text(JsonObject object, String key) {
        JsonElement element = object.get(key);
        boolean isText = element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString();
        return isText ? Optional.of(element.getAsString()) : Optional.empty();
    }

    private static Set<String> strings(JsonObject object, String key) {
        JsonElement element = object.get(key);
        Set<String> values = new LinkedHashSet<>();
        if (element != null && element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                if (values.size() < MAX_LIST && item.isJsonPrimitive() && item.getAsJsonPrimitive().isString()) {
                    values.add(item.getAsString());
                }
            }
        }
        return Set.copyOf(values);
    }
}
