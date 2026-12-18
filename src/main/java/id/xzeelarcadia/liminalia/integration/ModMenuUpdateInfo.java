/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.integration;

import com.terraformersmc.modmenu.api.UpdateChannel;
import com.terraformersmc.modmenu.api.UpdateInfo;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NullMarked;

record ModMenuUpdateInfo(String version, String link, UpdateChannel channel) implements UpdateInfo {
    @Override
    public boolean isUpdateAvailable() {
        return true;
    }

    @NullMarked
    @Override
    public Component getUpdateMessage() {
        return Component.translatable("liminalia.update.message", version);
    }

    @NullMarked
    @Override
    public String getDownloadLink() {
        return link;
    }

    @NullMarked
    @Override
    public UpdateChannel getUpdateChannel() {
        return channel;
    }
}
