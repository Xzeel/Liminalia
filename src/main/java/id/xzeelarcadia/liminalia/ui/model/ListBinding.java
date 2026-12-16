/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import id.xzeelarcadia.liminalia.config.BlacklistSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ListBinding {
    private final Supplier<List<String>> source;
    private final Consumer<List<String>> target;

    public ListBinding(Supplier<List<String>> source, Consumer<List<String>> target) {
        this.source = source;
        this.target = target;
    }

    public List<String> entries() {
        return List.copyOf(source.get());
    }

    public boolean add(String raw) {
        return BlacklistSettings.parseEntry(raw)
                .filter(entry -> !source.get().contains(entry))
                .map(entry -> {
                    List<String> updated = new ArrayList<>(source.get());
                    updated.add(entry);
                    target.accept(updated);
                    return true;
                })
                .orElse(false);
    }

    public void clear() {
        target.accept(new ArrayList<>());
    }

    public void remove(String entry) {
        List<String> updated = new ArrayList<>(source.get());
        if (updated.remove(entry)) {
            target.accept(updated);
        }
    }
}
