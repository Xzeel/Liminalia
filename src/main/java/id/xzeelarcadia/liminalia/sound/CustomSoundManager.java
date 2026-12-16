/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.sound;

import id.xzeelarcadia.liminalia.LiminaliaClient;
import id.xzeelarcadia.liminalia.config.TitleSettings;
import id.xzeelarcadia.liminalia.title.Title;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

public final class CustomSoundManager {
    public void play(Title title) {
        TitleSettings settings = title.settings();
        if (!settings.playSound || settings.soundVolume <= 0.0F) {
            return;
        }
        float pitch = Math.clamp(settings.soundPitch * title.soundPitchMultiplier(),
                TitleSettings.MIN_PITCH, TitleSettings.MAX_PITCH);
        SoundEvent event = SoundEvent.createVariableRangeEvent(LiminaliaClient.id(title.type().key()));
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, pitch, settings.soundVolume));
    }
}
