/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.compat;

import com.mojang.blaze3d.platform.InputConstants;
import id.xzeelarcadia.liminalia.util.ColorUtil;
import java.net.URI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Util;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.jspecify.annotations.Nullable;

public final class GameCompat {
    private GameCompat() {
    }

    public static void openUri(URI uri) {
        Util.getPlatform().openUri(uri);
    }

    public static InputConstants.Type keyboardType() {
        return InputConstants.Type.KEYSYM;
    }

    public static void setScreen(Minecraft client, @Nullable Screen screen) {
        client.gui.setScreen(screen);
    }

    public static boolean isScreenOpen(Minecraft client) {
        return client.gui.screen() != null;
    }

    public static int fogColor(EnvironmentAttributeMap attributes) {
        return color(attributes, EnvironmentAttributes.FOG_COLOR);
    }

    public static int skyColor(EnvironmentAttributeMap attributes) {
        return color(attributes, EnvironmentAttributes.SKY_COLOR);
    }

    private static int color(EnvironmentAttributeMap attributes, EnvironmentAttribute<Integer> attribute) {
        if (!attributes.contains(attribute)) {
            return ColorUtil.NO_COLOR;
        }
        int value = attributes.applyModifier(attribute, attribute.defaultValue());
        return value & 0xFFFFFF;
    }
}
