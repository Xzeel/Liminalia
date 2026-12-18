/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.config.ConfigManager;
import id.xzeelarcadia.liminalia.config.ParticleStyle;
import id.xzeelarcadia.liminalia.config.RevealStyle;
import id.xzeelarcadia.liminalia.config.SlideDirection;
import id.xzeelarcadia.liminalia.config.SuppressionAction;
import id.xzeelarcadia.liminalia.util.TextUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigManagerTest {
    @TempDir
    Path directory;

    @Test
    void mergesPartialFileOverPerTypeDefaults() throws IOException {
        Path file = directory.resolve("liminalia.json");
        Files.writeString(file, """
                {"dimension_title": {"scale": 99, "color": "#ff4444"}, "blacklist": {"biomes": ["Plains", null]}}
                """);
        ConfigManager manager = new ConfigManager(file);
        manager.load();
        assertEquals(8.0F, manager.config().dimensionTitle.scale);
        assertEquals("FF4444", manager.config().dimensionTitle.color);
        assertEquals(70, manager.config().dimensionTitle.displayTicks);
        assertEquals(List.of("minecraft:plains"), manager.config().blacklist.biomes);
    }

    @Test
    void keepsCurrentValuesAndBacksUpBrokenFiles() throws IOException {
        Path file = directory.resolve("liminalia.json");
        ConfigManager manager = new ConfigManager(file);
        manager.load();
        assertTrue(Files.exists(file));
        manager.config().biomeTitle.scale = 3.0F;
        Files.writeString(file, "{ broken");
        assertFalse(manager.reload());
        assertEquals(3.0F, manager.config().biomeTitle.scale);
        new ConfigManager(file).load();
        assertEquals("{ broken", Files.readString(directory.resolve("liminalia.json.bak")));
    }

    @Test
    void fallsBackOnInvalidEnumsAndClampsNewOptions() throws IOException {
        Path file = directory.resolve("liminalia.json");
        Files.writeString(file, """
                {"biome_title": {"reveal_style": "spin", "particle_count": 9999, "particle_style": "dot"},
                 "dimension_title": {"letterbox_height": 0.9},
                 "discovery": {"badge_text": "   ", "scale_multiplier": 50, "color_override": "zzz"}}
                """);
        ConfigManager manager = new ConfigManager(file);
        manager.load();
        assertEquals(RevealStyle.FADE, manager.config().biomeTitle.revealStyle);
        assertEquals(64, manager.config().biomeTitle.particleCount);
        assertEquals(ParticleStyle.DOT, manager.config().biomeTitle.particleStyle);
        assertEquals(0.3F, manager.config().dimensionTitle.letterboxHeight);
        assertEquals("DISCOVERED", manager.config().discovery.badgeText);
        assertEquals(2.0F, manager.config().discovery.scaleMultiplier);
        assertEquals("", manager.config().discovery.colorOverride);
        assertTrue(manager.config().biomeTitle.adaptiveColor);
        assertFalse(manager.config().dimensionTitle.adaptiveColor);
    }

    @Test
    void prettifiesUnknownIdentifiers() {
        assertEquals("Deep Dark Forest", TextUtil.prettify("surface/deep_dark_forest"));
    }

    @Test
    void clampsVersion120Options() throws IOException {
        Path file = directory.resolve("liminalia.json");
        Files.writeString(file, """
                {"biome_title": {"slide_direction": "diagonal", "echo_layers": 9, "echo_offset": -4,
                                 "gradient_color_end": "nope", "slide_ticks": 5000},
                 "dimension_title": {"impact_flash_ticks": 99, "impact_flash_intensity": 7},
                 "discovery": {"counter_format": "  "},
                 "smart_suppression": {"low_health_threshold": 4, "action": "explode", "combat_cooldown_ticks": -3}}
                """);
        ConfigManager manager = new ConfigManager(file);
        manager.load();
        assertEquals(SlideDirection.NONE, manager.config().biomeTitle.slideDirection);
        assertEquals(3, manager.config().biomeTitle.echoLayers);
        assertEquals(0.0F, manager.config().biomeTitle.echoOffset);
        assertEquals("A0C4FF", manager.config().biomeTitle.gradientColorEnd);
        assertEquals(100, manager.config().biomeTitle.slideTicks);
        assertEquals(12, manager.config().dimensionTitle.impactFlashTicks);
        assertEquals(1.0F, manager.config().dimensionTitle.impactFlashIntensity);
        assertEquals("Discovered {count}", manager.config().discovery.counterFormat);
        assertEquals(1.0F, manager.config().smartSuppression.lowHealthThreshold);
        assertEquals(SuppressionAction.QUEUE, manager.config().smartSuppression.action);
        assertEquals(0, manager.config().smartSuppression.combatCooldownTicks);
    }

    @Test
    void dimensionDefaultsEnableSlideGradientAndFlash() {
        ConfigManager manager = new ConfigManager(directory.resolve("fresh.json"));
        manager.load();
        assertEquals(SlideDirection.BOTTOM, manager.config().dimensionTitle.slideDirection);
        assertTrue(manager.config().dimensionTitle.gradientEnabled);
        assertEquals("FF8C00", manager.config().dimensionTitle.gradientColorEnd);
        assertTrue(manager.config().dimensionTitle.impactFlash);
        assertEquals(SlideDirection.NONE, manager.config().biomeTitle.slideDirection);
    }

    @Test
    void savesAndLoadsProfilesWithSafeNames() {
        ConfigManager manager = new ConfigManager(directory.resolve("liminalia.json"));
        manager.load();
        assertFalse(manager.hasProfile("slot1"));
        manager.config().biomeTitle.scale = 3.5F;
        assertTrue(manager.saveProfile("slot1"));
        assertTrue(manager.hasProfile("slot1"));
        manager.config().biomeTitle.scale = 1.0F;
        assertTrue(manager.loadProfile("slot1"));
        assertEquals(3.5F, manager.config().biomeTitle.scale);
        assertFalse(manager.saveProfile("../escape"));
        assertFalse(manager.loadProfile("missing"));
        assertFalse(manager.hasProfile("Bad Name"));
    }

    @Test
    void updateCheckerDefaultsOnAndPersists() throws IOException {
        Path file = directory.resolve("liminalia.json");
        Files.writeString(file, "{\"general\": {\"enabled\": true}}");
        ConfigManager manager = new ConfigManager(file);
        manager.load();
        assertTrue(manager.config().general.updateCheckerEnabled);
        manager.config().general.updateCheckerEnabled = false;
        manager.save();
        assertTrue(Files.readString(file).contains("\"update_checker_enabled\": false"));
        ConfigManager reloaded = new ConfigManager(file);
        reloaded.load();
        assertFalse(reloaded.config().general.updateCheckerEnabled);
    }
}
