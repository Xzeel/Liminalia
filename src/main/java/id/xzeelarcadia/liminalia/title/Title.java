/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.TitleSettings;

public record Title(TitleType type, String id, String name, String subtitle, int rgb,
                    boolean firstVisit, boolean tracked, String badge, String counter,
                    float scaleMultiplier, float soundPitchMultiplier,
                    TitleSettings settings, TitleAnimation animation, Letterbox letterbox,
                    TitleEffects effects) {
    public int totalChars() {
        return name.length() + subtitle.length();
    }

    public Title replayed() {
        return new Title(type, id, name, subtitle, rgb, firstVisit, false, badge, counter,
                scaleMultiplier, soundPitchMultiplier, settings, animation, letterbox, effects);
    }
}
