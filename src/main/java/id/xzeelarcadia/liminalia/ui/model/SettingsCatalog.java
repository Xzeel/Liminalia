/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import id.xzeelarcadia.liminalia.config.BlacklistSettings;
import id.xzeelarcadia.liminalia.config.ConfigManager;
import id.xzeelarcadia.liminalia.config.DimensionTitleSettings;
import id.xzeelarcadia.liminalia.config.DiscoverySettings;
import id.xzeelarcadia.liminalia.config.GeneralSettings;
import id.xzeelarcadia.liminalia.config.LiminaliaConfig;
import id.xzeelarcadia.liminalia.config.SupportLinks;
import id.xzeelarcadia.liminalia.config.SuppressionAction;
import id.xzeelarcadia.liminalia.config.SuppressionSettings;
import id.xzeelarcadia.liminalia.update.UpdateStatus;

import java.util.ArrayList;
import java.util.List;

public final class SettingsCatalog {
    public static final int PROFILE_SLOTS = 3;

    private static final String OPEN = "liminalia.ui.open";
    private static final TextRule OPTIONAL_COLOR = TextRule.color(true);

    private final ConfigManager manager;
    private final UiActions actions;
    private final Runnable refresh;
    private final Runnable close;

    public SettingsCatalog(ConfigManager manager, UiActions actions, Runnable refresh, Runnable close) {
        this.manager = manager;
        this.actions = actions;
        this.refresh = refresh;
        this.close = close;
    }

    public List<SettingRow> rows(SettingsCategory category) {
        LiminaliaConfig config = manager.config();
        LiminaliaConfig defaults = LiminaliaConfig.defaults();
        List<SettingRow> rows = new ArrayList<>();
        switch (category) {
            case GENERAL -> general(rows, config.general, defaults.general);
            case BIOME -> TitleRows.core(rows, config.biomeTitle, defaults.biomeTitle);
            case DIMENSION -> dimension(rows, config.dimensionTitle, defaults.dimensionTitle);
            case VISUAL_FX -> visualEffects(rows, config, defaults);
            case DISCOVERY -> discovery(rows, config.discovery, defaults.discovery);
            case SUPPRESSION -> suppression(rows, config.smartSuppression, defaults.smartSuppression);
            case BLACKLIST -> blacklist(rows, config.blacklist);
            case KEYBINDS -> keybinds(rows);
            case PROFILES -> profiles(rows);
            case HELP -> help(rows);
        }
        return rows;
    }

    public void resetCategory(SettingsCategory category) {
        rows(category).forEach(SettingRow::reset);
    }

    public void resetAll() {
        for (SettingsCategory category : SettingsCategory.values()) {
            if (category != SettingsCategory.HELP) {
                resetCategory(category);
            }
        }
    }

    private static void general(List<SettingRow> rows, GeneralSettings s, GeneralSettings d) {
        rows.add(Rows.toggle("enabled", () -> s.enabled, value -> s.enabled = value, d.enabled));
        rows.add(Rows.toggle("show_on_world_join", () -> s.showOnWorldJoin, value -> s.showOnWorldJoin = value, d.showOnWorldJoin));
        rows.add(Rows.toggle("update_checker_enabled", () -> s.updateCheckerEnabled, value -> s.updateCheckerEnabled = value,
                d.updateCheckerEnabled));
        rows.add(Rows.number("biome_stability_ticks", NumberSpec.whole(0, 200, 1),
                () -> s.biomeStabilityTicks, value -> s.biomeStabilityTicks = (int) value, d.biomeStabilityTicks));
        rows.add(Rows.number("biome_cooldown_ticks", NumberSpec.whole(0, 1200, 10),
                () -> s.biomeCooldownTicks, value -> s.biomeCooldownTicks = (int) value, d.biomeCooldownTicks));
        rows.add(Rows.number("biome_repeat_cooldown_ticks", NumberSpec.whole(0, 12000, 100),
                () -> s.biomeRepeatCooldownTicks, value -> s.biomeRepeatCooldownTicks = (int) value, d.biomeRepeatCooldownTicks));
        rows.add(Rows.info("language_note"));
    }

    private static void dimension(List<SettingRow> rows, DimensionTitleSettings s, DimensionTitleSettings d) {
        TitleRows.core(rows, s, d);
        TitleRows.dimensionCore(rows, s, d);
    }

    private static void visualEffects(List<SettingRow> rows, LiminaliaConfig config, LiminaliaConfig defaults) {
        rows.add(Rows.header("biome_effects"));
        TitleRows.effects(rows, config.biomeTitle, defaults.biomeTitle);
        rows.add(Rows.header("dimension_effects"));
        TitleRows.effects(rows, config.dimensionTitle, defaults.dimensionTitle);
        rows.add(Rows.header("dimension_cinematic"));
        TitleRows.cinematic(rows, config.dimensionTitle, defaults.dimensionTitle);
    }

    private static void discovery(List<SettingRow> rows, DiscoverySettings s, DiscoverySettings d) {
        rows.add(Rows.toggle("enabled", () -> s.enabled, value -> s.enabled = value, d.enabled));
        rows.add(Rows.text("badge_text", () -> s.badgeText, value -> s.badgeText = value,
                TextRule.plain(DiscoverySettings.MAX_BADGE_LENGTH), d.badgeText));
        rows.add(Rows.number("scale_multiplier", NumberSpec.decimal(1.0, 2.0, 0.05, 2),
                () -> s.scaleMultiplier, value -> s.scaleMultiplier = (float) value, d.scaleMultiplier));
        rows.add(Rows.text("color_override", () -> s.colorOverride, value -> s.colorOverride = value,
                OPTIONAL_COLOR, d.colorOverride));
        rows.add(Rows.number("sound_pitch_multiplier", NumberSpec.decimal(0.5, 2.0, 0.05, 2),
                () -> s.soundPitchMultiplier, value -> s.soundPitchMultiplier = (float) value, d.soundPitchMultiplier));
        rows.add(Rows.toggle("exploration_counter", () -> s.explorationCounter, value -> s.explorationCounter = value,
                d.explorationCounter));
        rows.add(Rows.text("counter_format", () -> s.counterFormat, value -> s.counterFormat = value,
                TextRule.plain(DiscoverySettings.MAX_COUNTER_FORMAT_LENGTH), d.counterFormat));
    }

    private static void suppression(List<SettingRow> rows, SuppressionSettings s, SuppressionSettings d) {
        rows.add(Rows.toggle("enabled", () -> s.enabled, value -> s.enabled = value, d.enabled));
        rows.add(Rows.toggle("suppress_in_combat", () -> s.suppressInCombat, value -> s.suppressInCombat = value,
                d.suppressInCombat));
        rows.add(Rows.number("combat_cooldown_ticks", NumberSpec.whole(0, 1200, 10),
                () -> s.combatCooldownTicks, value -> s.combatCooldownTicks = (int) value, d.combatCooldownTicks));
        rows.add(Rows.toggle("suppress_low_health", () -> s.suppressLowHealth, value -> s.suppressLowHealth = value,
                d.suppressLowHealth));
        rows.add(Rows.number("low_health_threshold", NumberSpec.decimal(0.0, 1.0, 0.05, 2),
                () -> s.lowHealthThreshold, value -> s.lowHealthThreshold = (float) value, d.lowHealthThreshold));
        rows.add(Rows.toggle("suppress_when_gui_open", () -> s.suppressWhenGuiOpen, value -> s.suppressWhenGuiOpen = value,
                d.suppressWhenGuiOpen));
        rows.add(Rows.choice("action", SuppressionAction.class, () -> s.action, value -> s.action = value, d.action));
        rows.add(Rows.number("queue_timeout_ticks", NumberSpec.whole(0, 12000, 100),
                () -> s.queueTimeoutTicks, value -> s.queueTimeoutTicks = (int) value, d.queueTimeoutTicks));
    }

    private static void blacklist(List<SettingRow> rows, BlacklistSettings s) {
        listSection(rows, "biomes", new ListBinding(() -> s.biomes, value -> s.biomes = value));
        listSection(rows, "dimensions", new ListBinding(() -> s.dimensions, value -> s.dimensions = value));
    }

    private static void listSection(List<SettingRow> rows, String key, ListBinding list) {
        rows.add(Rows.header(key));
        rows.add(new SettingRow.ListInput(key, list));
        for (String entry : list.entries()) {
            rows.add(new SettingRow.ListEntry(key, entry, () -> list.remove(entry)));
        }
    }

    private void keybinds(List<SettingRow> rows) {
        rows.add(Rows.info("keybind_replay"));
        rows.add(Rows.info("keybind_settings"));
        rows.add(Rows.info("keybind_where"));
        rows.add(Rows.action("replay_now", "liminalia.ui.run", () -> true, () -> {
            close.run();
            actions.replayLastTitle();
        }));
    }

    private void profiles(List<SettingRow> rows) {
        rows.add(Rows.info("profiles_note"));
        for (int slot = 1; slot <= PROFILE_SLOTS; slot++) {
            String name = "slot" + slot;
            rows.add(Rows.action("profile_save_" + slot, "liminalia.ui.save", () -> true, () -> {
                manager.saveProfile(name);
                refresh.run();
            }));
            rows.add(Rows.action("profile_load_" + slot, "liminalia.ui.load", () -> manager.hasProfile(name), () -> {
                manager.loadProfile(name);
                refresh.run();
            }));
        }
        rows.add(Rows.header("danger_zone"));
        rows.add(Rows.action("reset_all", "liminalia.ui.reset", () -> true, () -> {
            resetAll();
            refresh.run();
        }));
    }

    private void updates(List<SettingRow> rows) {
        switch (actions.updateStatus()) {
            case UpdateStatus.Available(var version, var url, _) -> {
                rows.add(Rows.header("updates"));
                rows.add(Rows.info("update_available", version));
                rows.add(Rows.action("update_open", OPEN, () -> true, () -> actions.openUrl(url)));
            }
            case UpdateStatus.Current _ -> updateNote(rows, "update_current");
            case UpdateStatus.Pending _ -> updateNote(rows, "update_checking");
            case UpdateStatus.Disabled _, UpdateStatus.Failed _ -> {
            }
        }
    }

    private static void updateNote(List<SettingRow> rows, String key) {
        rows.add(Rows.header("updates"));
        rows.add(Rows.info(key));
    }

    private void help(List<SettingRow> rows) {
        rows.add(Rows.header("support"));
        rows.add(Rows.info("donate_note"));
        rows.add(Rows.action("donate", "liminalia.ui.donate", () -> true, () -> actions.openUrl(SupportLinks.DONATE)));
        rows.add(Rows.action("discord", OPEN, () -> true, () -> actions.openUrl(SupportLinks.DISCORD)));
        rows.add(Rows.action("wiki", OPEN, () -> true, () -> actions.openUrl(SupportLinks.WIKI)));
        rows.add(Rows.action("bug_report", OPEN, () -> true, () -> actions.openUrl(SupportLinks.BUG_REPORT)));
        rows.add(Rows.action("copy_debug", "liminalia.ui.copy", () -> true,
                () -> actions.copyToClipboard(actions.debugInfo())));
        updates(rows);
        rows.add(Rows.header("about"));
        rows.add(Rows.info("about_description"));
        rows.add(Rows.spacer());
        rows.add(Rows.info("credits_developer"));
        rows.add(Rows.info("credits_inspiration"));
        rows.add(Rows.info("copyright"));
        rows.add(Rows.spacer());
        rows.add(Rows.info("version", actions.modVersion(), actions.minecraftVersion()));
    }
}
