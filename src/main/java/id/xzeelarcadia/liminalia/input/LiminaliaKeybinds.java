/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.input;

import com.mojang.blaze3d.platform.InputConstants;
import id.xzeelarcadia.liminalia.LiminaliaClient;
import id.xzeelarcadia.liminalia.command.ChatPrefix;
import id.xzeelarcadia.liminalia.compat.GameCompat;
import id.xzeelarcadia.liminalia.title.TitleManager;
import id.xzeelarcadia.liminalia.ui.SettingsLauncher;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class LiminaliaKeybinds {
    private static final int UNBOUND = InputConstants.UNKNOWN.getValue();

    private final TitleManager titles;
    private final SettingsLauncher settings;
    private final KeyMapping replay;
    private final KeyMapping openSettings;

    public LiminaliaKeybinds(TitleManager titles, SettingsLauncher settings) {
        this.titles = titles;
        this.settings = settings;
        KeyMapping.Category category = KeyMapping.Category.register(LiminaliaClient.id("main"));
        this.replay = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.liminalia.replay_last_title", GameCompat.keyboardType(), InputConstants.KEY_R, category));
        this.openSettings = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.liminalia.open_settings", GameCompat.keyboardType(), UNBOUND, category));
    }

    public void clearInvalidBindings() {
        if (KeyMappingHelper.getBoundKeyOf(openSettings).getValue() < 0) {
            openSettings.setKey(InputConstants.UNKNOWN);
        }
    }

    public void tick(Minecraft client) {
        while (replay.consumeClick()) {
            if (client.player != null && !titles.replay()) {
                client.player.sendSystemMessage(ChatPrefix.info("liminalia.command.replay.none"));
            }
        }
        while (openSettings.consumeClick()) {
            settings.open(client);
        }
    }
}
