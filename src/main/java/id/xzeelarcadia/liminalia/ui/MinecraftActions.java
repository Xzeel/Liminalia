/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui;

import id.xzeelarcadia.liminalia.LiminaliaClient;
import id.xzeelarcadia.liminalia.command.ChatPrefix;
import id.xzeelarcadia.liminalia.compat.GameCompat;
import id.xzeelarcadia.liminalia.config.ConfigManager;
import id.xzeelarcadia.liminalia.title.TitleManager;
import id.xzeelarcadia.liminalia.ui.model.DebugInfo;
import id.xzeelarcadia.liminalia.ui.model.UiActions;
import id.xzeelarcadia.liminalia.update.UpdateService;
import id.xzeelarcadia.liminalia.update.UpdateStatus;
import id.xzeelarcadia.liminalia.util.ModInfo;
import id.xzeelarcadia.liminalia.util.UrlValidator;
import net.minecraft.client.Minecraft;

final class MinecraftActions implements UiActions {
    private final ConfigManager manager;
    private final TitleManager titles;
    private final UpdateService updates;

    MinecraftActions(ConfigManager manager, TitleManager titles, UpdateService updates) {
        this.manager = manager;
        this.titles = titles;
        this.updates = updates;
    }

    @Override
    public void openUrl(String url) {
        UrlValidator.parse(url).ifPresent(GameCompat::openUri);
    }

    @Override
    public void copyToClipboard(String text) {
        Minecraft.getInstance().keyboardHandler.setClipboard(text);
    }

    @Override
    public void replayLastTitle() {
        Minecraft client = Minecraft.getInstance();
        if (!titles.replay() && client.player != null) {
            client.player.sendSystemMessage(ChatPrefix.info("liminalia.command.replay.none"));
        }
    }

    @Override
    public String debugInfo() {
        return DebugInfo.build(modVersion(), minecraftVersion(), ModInfo.version("fabricloader"),
                System.getProperty("java.version", ModInfo.UNKNOWN), manager.config());
    }

    @Override
    public String modVersion() {
        return ModInfo.version(LiminaliaClient.MOD_ID);
    }

    @Override
    public String minecraftVersion() {
        return ModInfo.version("minecraft");
    }

    @Override
    public UpdateStatus updateStatus() {
        return updates.status();
    }
}
