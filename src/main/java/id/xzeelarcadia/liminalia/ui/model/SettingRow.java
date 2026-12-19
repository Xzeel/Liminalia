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

public sealed interface SettingRow {
    String key();

    default void reset() {
    }

    record Header(String key) implements SettingRow {
    }

    record Info(String key, List<String> arguments) implements SettingRow {
    }

    record Spacer() implements SettingRow {
        @Override
        public String key() {
            return "spacer";
        }
    }

    record Toggle(String key, BooleanSupplier get, Consumer<Boolean> set, boolean defaultValue)
            implements SettingRow {
        public void flip() {
            set.accept(!get.getAsBoolean());
        }

        @Override
        public void reset() {
            set.accept(defaultValue);
        }
    }

    record Choice<E extends Enum<E>>(String key, Class<E> type, Supplier<E> get, Consumer<E> set, E defaultValue)
            implements SettingRow {
        public void cycle() {
            E[] values = type.getEnumConstants();
            set.accept(values[(get.get().ordinal() + 1) % values.length]);
        }

        @Override
        public void reset() {
            set.accept(defaultValue);
        }
    }

    record Numeric(String key, NumberSpec spec, DoubleSupplier get, DoubleConsumer set, double defaultValue)
            implements SettingRow {
        public void step(int direction) {
            set.accept(spec.stepped(get.getAsDouble(), direction));
        }

        public void setFraction(double fraction) {
            set.accept(spec.fromFraction(fraction));
        }

        public double fraction() {
            return spec.fraction(get.getAsDouble());
        }

        public String display() {
            return spec.format(get.getAsDouble());
        }

        @Override
        public void reset() {
            set.accept(defaultValue);
        }
    }

    record TextField(String key, Supplier<String> get, Consumer<String> set, TextRule rule, String defaultValue)
            implements SettingRow {
        public boolean apply(String value) {
            if (!rule.accepts(value)) {
                return false;
            }
            set.accept(value);
            return true;
        }

        @Override
        public void reset() {
            set.accept(defaultValue);
        }
    }

    record Action(String key, String buttonKey, BooleanSupplier enabled, Runnable run) implements SettingRow {
    }

    record ListInput(String key, ListBinding list) implements SettingRow {
        @Override
        public void reset() {
            list.clear();
        }
    }

    record ListEntry(String key, String value, Runnable remove) implements SettingRow {
    }
}
