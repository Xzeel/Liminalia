/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.regex.Pattern;

public final class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("Liminalia");
    private static final Gson GSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static final Pattern PROFILE_NAME = Pattern.compile("[a-z0-9_-]{1,32}");
    private static final String PROFILE_DIRECTORY = "liminalia-profiles";

    private final Path file;
    private LiminaliaConfig config = LiminaliaConfig.defaults();

    public ConfigManager(Path file) {
        this.file = file;
    }

    public LiminaliaConfig config() {
        return config;
    }

    public void load() {
        if (Files.notExists(file)) {
            save();
            return;
        }
        try {
            config = read(file);
            save();
        } catch (IOException | JsonParseException | IllegalStateException | NumberFormatException exception) {
            LOGGER.error("Invalid config {}, using defaults", file, exception);
            backup();
        }
    }

    public boolean reload() {
        if (Files.notExists(file)) {
            config = LiminaliaConfig.defaults();
            return save();
        }
        try {
            config = read(file);
            return true;
        } catch (IOException | JsonParseException | IllegalStateException | NumberFormatException exception) {
            LOGGER.error("Could not reload config {}, keeping current values", file, exception);
            return false;
        }
    }

    public boolean save() {
        config.sanitize();
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(temporary, GSON.toJson(config), StandardCharsets.UTF_8);
            move(temporary);
            return true;
        } catch (IOException exception) {
            LOGGER.error("Could not save config {}", file, exception);
            return false;
        }
    }

    public boolean hasProfile(String name) {
        Path path = profilePath(name);
        return path != null && Files.isRegularFile(path);
    }

    public boolean saveProfile(String name) {
        Path path = profilePath(name);
        if (path == null) {
            return false;
        }
        config.sanitize();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(config), StandardCharsets.UTF_8);
            return true;
        } catch (IOException exception) {
            LOGGER.error("Could not save profile {}", path, exception);
            return false;
        }
    }

    public boolean loadProfile(String name) {
        Path path = profilePath(name);
        if (path == null || Files.notExists(path)) {
            return false;
        }
        try {
            config = read(path);
            return save();
        } catch (IOException | JsonParseException | IllegalStateException | NumberFormatException exception) {
            LOGGER.error("Could not load profile {}", path, exception);
            return false;
        }
    }

    private Path profilePath(String name) {
        if (name == null || !PROFILE_NAME.matcher(name).matches()) {
            return null;
        }
        return file.resolveSibling(PROFILE_DIRECTORY).resolve(name + ".json");
    }

    private LiminaliaConfig read(Path source) throws IOException {
        JsonElement parsed = JsonParser.parseString(Files.readString(source, StandardCharsets.UTF_8));
        JsonObject merged = GSON.toJsonTree(LiminaliaConfig.defaults()).getAsJsonObject();
        merge(merged, parsed.getAsJsonObject());
        LiminaliaConfig loaded = GSON.fromJson(merged, LiminaliaConfig.class);
        loaded.sanitize();
        return loaded;
    }

    private static void merge(JsonObject target, JsonObject source) {
        for (Map.Entry<String, JsonElement> entry : source.entrySet()) {
            JsonElement incoming = entry.getValue();
            JsonElement existing = target.get(entry.getKey());
            if (incoming.isJsonNull()) {
                continue;
            }
            if (existing != null && existing.isJsonObject()) {
                merge(existing.getAsJsonObject(), incoming.getAsJsonObject());
            } else {
                target.add(entry.getKey(), incoming);
            }
        }
    }

    private void move(Path temporary) throws IOException {
        try {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            LOGGER.debug("Atomic move unsupported for {}", file, exception);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void backup() {
        try {
            Files.copy(file, file.resolveSibling(file.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            LOGGER.error("Could not back up config {}", file, exception);
        }
    }
}
