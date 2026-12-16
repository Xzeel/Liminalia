/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.command;

import id.xzeelarcadia.liminalia.util.ColorUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class ChatPrefix {
    public static final int PRIMARY = 0xA78BFA;
    public static final int SECONDARY = 0xC4B5FD;
    private static final String NAME = "Liminalia";
    private static final String SEPARATOR = "»";

    private ChatPrefix() {
    }

    public static MutableComponent prefix() {
        MutableComponent name = Component.empty();
        for (int index = 0; index < NAME.length(); index++) {
            int color = ColorUtil.mix(PRIMARY, SECONDARY, (float) index / (NAME.length() - 1));
            name.append(Component.literal(String.valueOf(NAME.charAt(index)))
                    .withColor(color)
                    .withStyle(ChatFormatting.BOLD));
        }
        return name.append(" ").append(Component.literal(SEPARATOR).withStyle(ChatFormatting.DARK_GRAY)).append(" ");
    }

    public static Component info(String key, Object... arguments) {
        return prefix().append(Component.translatable(key, arguments).withStyle(ChatFormatting.GRAY));
    }

    public static Component error(String key, Object... arguments) {
        return prefix().append(Component.translatable(key, arguments).withStyle(ChatFormatting.RED));
    }

    public static Component highlight(String value) {
        return Component.literal(value).withStyle(ChatFormatting.WHITE);
    }
}
