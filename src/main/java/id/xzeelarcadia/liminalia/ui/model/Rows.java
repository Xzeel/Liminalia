/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

final class Rows {
    private Rows() {
    }

    static SettingRow header(String key) {
        return new SettingRow.Header(key);
    }

    static SettingRow spacer() {
        return new SettingRow.Spacer();
    }

    static SettingRow info(String key, String... arguments) {
        return new SettingRow.Info(key, List.of(arguments));
    }

    static SettingRow toggle(String key, BooleanSupplier get, Consumer<Boolean> set, boolean defaultValue) {
        return new SettingRow.Toggle(key, get, set, defaultValue);
    }

    static <E extends Enum<E>> SettingRow choice(String key, Class<E> type, Supplier<E> get, Consumer<E> set, E defaultValue) {
        return new SettingRow.Choice<>(key, type, get, set, defaultValue);
    }

    static SettingRow number(String key, NumberSpec spec, DoubleSupplier get, DoubleConsumer set, double defaultValue) {
        return new SettingRow.Numeric(key, spec, get, set, defaultValue);
    }

    static SettingRow text(String key, Supplier<String> get, Consumer<String> set, TextRule rule, String defaultValue) {
        return new SettingRow.TextField(key, get, set, rule, defaultValue);
    }

    static SettingRow action(String key, String buttonKey, BooleanSupplier enabled, Runnable run) {
        return new SettingRow.Action(key, buttonKey, enabled, run);
    }
}
