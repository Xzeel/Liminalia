/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import id.xzeelarcadia.liminalia.config.ConfigManager;
import id.xzeelarcadia.liminalia.config.RevealStyle;
import id.xzeelarcadia.liminalia.config.SupportLinks;
import id.xzeelarcadia.liminalia.ui.model.DebugInfo;
import id.xzeelarcadia.liminalia.ui.model.SettingRow;
import id.xzeelarcadia.liminalia.ui.model.SettingsCatalog;
import id.xzeelarcadia.liminalia.ui.model.SettingsCategory;
import id.xzeelarcadia.liminalia.ui.model.UiActions;
import id.xzeelarcadia.liminalia.update.UpdateStatus;
import id.xzeelarcadia.liminalia.update.VersionType;
import id.xzeelarcadia.liminalia.util.UrlValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsCatalogTest {
    private static final class RecordingActions implements UiActions {
        private final List<String> opened = new ArrayList<>();
        private final List<String> copied = new ArrayList<>();
        private int replays;
        private UpdateStatus status = UpdateStatus.PENDING;

        @Override
        public void openUrl(String url) {
            opened.add(url);
        }

        @Override
        public void copyToClipboard(String text) {
            copied.add(text);
        }

        @Override
        public void replayLastTitle() {
            replays++;
        }

        @Override
        public String debugInfo() {
            return "debug";
        }

        @Override
        public String modVersion() {
            return "1.3.1";
        }

        @Override
        public String minecraftVersion() {
            return "26.3";
        }

        @Override
        public UpdateStatus updateStatus() {
            return status;
        }
    }

    @TempDir
    Path directory;

    private ConfigManager manager;
    private RecordingActions actions;
    private SettingsCatalog catalog;
    private int refreshes;
    private int closes;

    private void setUp() {
        manager = new ConfigManager(directory.resolve("liminalia.json"));
        manager.load();
        actions = new RecordingActions();
        refreshes = 0;
        closes = 0;
        catalog = new SettingsCatalog(manager, actions, () -> refreshes++, () -> closes++);
    }

    @Test
    void everyCategoryProducesRows() {
        setUp();
        for (SettingsCategory category : SettingsCategory.values()) {
            assertFalse(catalog.rows(category).isEmpty());
        }
    }

    @Test
    void everyRowHasLanguageEntries() throws IOException {
        setUp();
        JsonObject lang = language();
        List<UpdateStatus> statuses = List.of(UpdateStatus.PENDING, UpdateStatus.CURRENT, UpdateStatus.FAILED,
                UpdateStatus.DISABLED, new UpdateStatus.Available("1.3.2", "https://modrinth.com/project/x/version/y",
                        VersionType.RELEASE));
        for (UpdateStatus status : statuses) {
            actions.status = status;
            for (SettingsCategory category : SettingsCategory.values()) {
                assertTrue(lang.has(category.labelKey()));
                assertTrue(lang.has(category.descriptionKey()));
                checkLanguage(lang, catalog.rows(category));
            }
        }
        assertTrue(lang.has("liminalia.update.message"));
    }

    private static void checkLanguage(JsonObject lang, List<SettingRow> rows) {
        for (SettingRow row : rows) {
            String key = row.key();
            switch (row) {
                case SettingRow.Header _ -> assertTrue(lang.has("liminalia.config.header." + key), key);
                case SettingRow.Info _ -> assertTrue(lang.has("liminalia.config.info." + key), key);
                case SettingRow.Spacer _ -> {
                }
                case SettingRow.ListEntry _ -> {
                }
                default -> {
                    assertTrue(lang.has("liminalia.config.option." + key), key);
                    assertTrue(lang.has("liminalia.config.desc." + key), key);
                }
            }
            if (row instanceof SettingRow.Action action) {
                assertTrue(lang.has(action.buttonKey()), action.buttonKey());
            }
        }
    }

    @Test
    void helpShowsUpdateStateAndOpensTheModrinthPage() {
        setUp();
        String page = "https://modrinth.com/project/liminalia/version/Ver12345";
        actions.status = new UpdateStatus.Available("1.3.2", page, VersionType.RELEASE);
        List<SettingRow> rows = catalog.rows(SettingsCategory.HELP);
        SettingRow.Info info = (SettingRow.Info) find(rows, "update_available");
        assertEquals(List.of("1.3.2"), info.arguments());
        ((SettingRow.Action) find(rows, "update_open")).run().run();
        assertEquals(List.of(page), actions.opened);

        actions.status = UpdateStatus.CURRENT;
        assertNotNull(find(catalog.rows(SettingsCategory.HELP), "update_current"));
        actions.status = UpdateStatus.PENDING;
        assertNotNull(find(catalog.rows(SettingsCategory.HELP), "update_checking"));
    }

    @Test
    void helpHidesUpdatesWhenDisabledOrFailed() {
        setUp();
        for (UpdateStatus status : List.of(UpdateStatus.DISABLED, UpdateStatus.FAILED)) {
            actions.status = status;
            assertTrue(catalog.rows(SettingsCategory.HELP).stream().noneMatch(row -> row.key().startsWith("update_")));
            assertTrue(catalog.rows(SettingsCategory.HELP).stream().noneMatch(row -> row.key().equals("updates")));
        }
    }

    @Test
    void generalHasUpdateCheckerToggleThatResets() {
        setUp();
        SettingRow.Toggle toggle = (SettingRow.Toggle) find(catalog.rows(SettingsCategory.GENERAL), "update_checker_enabled");
        assertTrue(manager.config().general.updateCheckerEnabled);
        toggle.flip();
        assertFalse(manager.config().general.updateCheckerEnabled);
        toggle.reset();
        assertTrue(manager.config().general.updateCheckerEnabled);
    }

    @Test
    void togglesChoicesAndNumbersWriteToConfig() {
        setUp();
        List<SettingRow> rows = catalog.rows(SettingsCategory.BIOME);
        SettingRow.Toggle enabled = (SettingRow.Toggle) find(rows, "enabled");
        enabled.flip();
        assertFalse(manager.config().biomeTitle.enabled);
        SettingRow.Choice<?> reveal = (SettingRow.Choice<?>) find(rows, "reveal_style");
        reveal.cycle();
        assertEquals(RevealStyle.TYPEWRITER, manager.config().biomeTitle.revealStyle);
        SettingRow.Numeric scale = (SettingRow.Numeric) find(rows, "scale");
        scale.step(1);
        assertEquals(1.7F, manager.config().biomeTitle.scale);
        scale.setFraction(1.0);
        assertEquals(8.0F, manager.config().biomeTitle.scale);
    }

    @Test
    void textRowsRejectInvalidValues() {
        setUp();
        List<SettingRow> rows = catalog.rows(SettingsCategory.DIMENSION);
        SettingRow.TextField color = (SettingRow.TextField) find(rows, "color");
        assertFalse(color.apply("not-a-color"));
        assertEquals("FFD700", manager.config().dimensionTitle.color);
        assertTrue(color.apply("00FF88"));
        assertEquals("00FF88", manager.config().dimensionTitle.color);
    }

    @Test
    void resetCategoryRestoresDefaults() {
        setUp();
        manager.config().biomeTitle.scale = 5.0F;
        manager.config().biomeTitle.enabled = false;
        manager.config().biomeTitle.color = "123456";
        catalog.resetCategory(SettingsCategory.BIOME);
        assertEquals(1.6F, manager.config().biomeTitle.scale);
        assertTrue(manager.config().biomeTitle.enabled);
        assertEquals("FFFFFF", manager.config().biomeTitle.color);
        assertEquals(2.8F, manager.config().dimensionTitle.scale);
    }

    @Test
    void visualEffectsCoverBothTitleTypes() {
        setUp();
        manager.config().dimensionTitle.letterboxHeight = 0.2F;
        manager.config().biomeTitle.echoLayers = 3;
        catalog.resetCategory(SettingsCategory.VISUAL_FX);
        assertEquals(0.10F, manager.config().dimensionTitle.letterboxHeight);
        assertEquals(2, manager.config().biomeTitle.echoLayers);
    }

    @Test
    void blacklistRowsFollowConfigAndResetClearsThem() {
        setUp();
        SettingRow.ListInput input = (SettingRow.ListInput) catalog.rows(SettingsCategory.BLACKLIST).stream()
                .filter(SettingRow.ListInput.class::isInstance).findFirst().orElseThrow();
        assertTrue(input.list().add("plains"));
        assertEquals(List.of("minecraft:plains"), manager.config().blacklist.biomes);
        long entries = catalog.rows(SettingsCategory.BLACKLIST).stream().filter(SettingRow.ListEntry.class::isInstance).count();
        assertEquals(1L, entries);
        SettingRow.ListEntry entry = (SettingRow.ListEntry) catalog.rows(SettingsCategory.BLACKLIST).stream()
                .filter(SettingRow.ListEntry.class::isInstance).findFirst().orElseThrow();
        entry.remove().run();
        assertTrue(manager.config().blacklist.biomes.isEmpty());
        input.list().add("plains");
        catalog.resetCategory(SettingsCategory.BLACKLIST);
        assertTrue(manager.config().blacklist.biomes.isEmpty());
    }

    @Test
    void aboutSectionKeepsDescriptionAndSpacing() {
        setUp();
        List<String> keys = catalog.rows(SettingsCategory.HELP).stream().map(SettingRow::key).toList();
        int about = keys.indexOf("about");
        assertEquals(List.of("about", "about_description", "spacer", "credits_developer", "credits_inspiration",
                "copyright", "spacer", "version"), keys.subList(about, about + 8));
    }

    @Test
    void helpLinksAreFixedAndAlwaysEnabled() {
        setUp();
        List<SettingRow> help = catalog.rows(SettingsCategory.HELP);
        assertTrue(help.stream().noneMatch(row -> row instanceof SettingRow.TextField));
        String[] keys = {"donate", "discord", "wiki", "bug_report"};
        String[] urls = {SupportLinks.DONATE, SupportLinks.DISCORD, SupportLinks.WIKI, SupportLinks.BUG_REPORT};
        for (int index = 0; index < keys.length; index++) {
            SettingRow.Action action = (SettingRow.Action) find(help, keys[index]);
            assertTrue(action.enabled().getAsBoolean());
            action.run().run();
            assertTrue(UrlValidator.isAcceptable(urls[index]));
        }
        assertEquals(List.of(urls), actions.opened);
        SettingRow.Action copy = (SettingRow.Action) find(help, "copy_debug");
        copy.run().run();
        assertEquals(List.of("debug"), actions.copied);
    }

    @Test
    void profilesSaveLoadAndRefresh() {
        setUp();
        SettingRow.Action load = (SettingRow.Action) find(catalog.rows(SettingsCategory.PROFILES), "profile_load_1");
        assertFalse(load.enabled().getAsBoolean());
        manager.config().biomeTitle.scale = 4.0F;
        ((SettingRow.Action) find(catalog.rows(SettingsCategory.PROFILES), "profile_save_1")).run().run();
        manager.config().biomeTitle.scale = 2.0F;
        load = (SettingRow.Action) find(catalog.rows(SettingsCategory.PROFILES), "profile_load_1");
        assertTrue(load.enabled().getAsBoolean());
        load.run().run();
        assertEquals(4.0F, manager.config().biomeTitle.scale);
        assertEquals(2, refreshes);
    }

    @Test
    void resetEverythingAndReplayActions() {
        setUp();
        manager.config().general.enabled = false;
        manager.config().smartSuppression.enabled = false;
        ((SettingRow.Action) find(catalog.rows(SettingsCategory.PROFILES), "reset_all")).run().run();
        assertTrue(manager.config().general.enabled);
        assertTrue(manager.config().smartSuppression.enabled);
        assertEquals(1, refreshes);
        ((SettingRow.Action) find(catalog.rows(SettingsCategory.KEYBINDS), "replay_now")).run().run();
        assertEquals(1, closes);
        assertEquals(1, actions.replays);
    }

    @Test
    void debugInfoSummarizesWithoutPersonalData() {
        setUp();
        String info = DebugInfo.build("1.3.1+26.3", "26.3", "0.20.1", "25.0.1", manager.config());
        assertTrue(info.contains("Liminalia 1.3.1+26.3"));
        assertTrue(info.contains("update_checker=true"));
        assertTrue(info.contains("Minecraft 26.3"));
        assertTrue(info.contains("Fabric Loader 0.20.1"));
        assertFalse(info.contains(directory.toString()));
    }

    private static SettingRow find(List<SettingRow> rows, String key) {
        return rows.stream().filter(row -> row.key().equals(key)).findFirst().orElseThrow();
    }

    private static JsonObject language() throws IOException {
        try (InputStream stream = SettingsCatalogTest.class.getResourceAsStream("/assets/liminalia/lang/en_us.json")) {
            assertNotNull(stream);
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        }
    }
}
