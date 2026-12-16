/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.discovery;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import id.xzeelarcadia.liminalia.title.Title;
import id.xzeelarcadia.liminalia.title.TitleType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

public final class DiscoveryTracker {
    private static final Logger LOGGER = LoggerFactory.getLogger("Liminalia");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final long FLUSH_TIMEOUT_SECONDS = 3L;

    private final Path file;
    private final ExecutorService saver;
    private final Map<TitleType, Set<String>> visited = new EnumMap<>(TitleType.class);

    public DiscoveryTracker(Path file, ExecutorService saver) {
        this.file = file;
        this.saver = saver;
        for (TitleType type : TitleType.values()) {
            visited.put(type, new HashSet<>());
        }
    }

    public static ExecutorService newSaver() {
        return Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "liminalia-discovery");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void load() {
        if (Files.notExists(file)) {
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            for (TitleType type : TitleType.values()) {
                JsonElement entries = root.get(section(type));
                if (entries != null && entries.isJsonArray()) {
                    readEntries(entries.getAsJsonArray(), visited.get(type));
                }
            }
        } catch (IOException | JsonParseException | IllegalStateException exception) {
            LOGGER.error("Invalid discovery file {}, starting empty", file, exception);
            backup();
        }
    }

    public boolean isDiscovered(TitleType type, String id) {
        return visited.get(type).contains(id);
    }

    public int count(TitleType type) {
        return visited.get(type).size();
    }

    public boolean markDiscovered(TitleType type, String id) {
        boolean added = visited.get(type).add(id);
        if (added) {
            save();
        }
        return added;
    }

    public void record(Title title) {
        if (title.tracked() && title.firstVisit()) {
            markDiscovered(title.type(), title.id());
        }
    }

    public void reset() {
        visited.values().forEach(Set::clear);
        save();
    }

    public void flush() {
        saver.shutdown();
        try {
            if (!saver.awaitTermination(FLUSH_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                LOGGER.warn("Discovery data was not fully written before shutdown");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static String section(TitleType type) {
        return type.key() + "s";
    }

    private static void readEntries(JsonArray entries, Set<String> target) {
        for (JsonElement entry : entries) {
            if (entry.isJsonPrimitive()) {
                target.add(entry.getAsString());
            }
        }
    }

    private void save() {
        JsonObject root = new JsonObject();
        for (TitleType type : TitleType.values()) {
            JsonArray entries = new JsonArray();
            visited.get(type).stream().sorted().forEach(entries::add);
            root.add(section(type), entries);
        }
        String json = GSON.toJson(root);
        try {
            saver.execute(() -> write(json));
        } catch (RejectedExecutionException exception) {
            write(json);
        }
    }

    private void write(String json) {
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(temporary, json, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                LOGGER.debug("Atomic move unsupported for {}", file, exception);
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            LOGGER.error("Could not save discovery file {}", file, exception);
        }
    }

    private void backup() {
        try {
            Files.copy(file, file.resolveSibling(file.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            LOGGER.error("Could not back up discovery file {}", file, exception);
        }
    }
}
