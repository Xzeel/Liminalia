/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui;

import id.xzeelarcadia.liminalia.ui.model.Rect;
import id.xzeelarcadia.liminalia.ui.model.SettingRow;
import id.xzeelarcadia.liminalia.ui.model.SettingsCategory;
import id.xzeelarcadia.liminalia.ui.model.SettingsLayout;
import id.xzeelarcadia.liminalia.util.ColorUtil;
import id.xzeelarcadia.liminalia.util.TextFit;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.OptionalInt;

final class SettingsPainter {
    private static final String LABEL_PREFIX = "liminalia.config.option.";
    private static final String DESCRIPTION_PREFIX = "liminalia.config.desc.";
    private static final String HEADER_PREFIX = "liminalia.config.header.";
    private static final String INFO_PREFIX = "liminalia.config.info.";

    private final Font font;

    SettingsPainter(Font font) {
        this.font = font;
    }

    void frame(GuiGraphicsExtractor graphics, SettingsLayout layout, SettingsCategory current,
               int mouseX, int mouseY, boolean resetArmed) {
        Rect panel = layout.panel();
        graphics.fill(panel.x() - 1, panel.y() - 1, panel.right() + 1, panel.bottom() + 1, UiPalette.BORDER);
        graphics.fill(panel.x(), panel.y(), panel.right(), panel.bottom(), UiPalette.PANEL);
        Rect sidebar = layout.sidebar();
        graphics.fill(sidebar.x(), sidebar.y(), sidebar.right(), sidebar.bottom(), UiPalette.SIDEBAR);
        graphics.fill(sidebar.right(), sidebar.y(), sidebar.right() + 1, sidebar.bottom(), UiPalette.BORDER);

        gradient(graphics, translate("liminalia.ui.logo"), sidebar.x() + 8, sidebar.y() + 8, true);
        button(graphics, layout.doneButton(), translate("liminalia.ui.done"), true, mouseX, mouseY);
        SettingsCategory[] categories = SettingsCategory.values();
        for (int index = 0; index < categories.length; index++) {
            entry(graphics, layout.entry(index), categories[index], categories[index] == current, mouseX, mouseY);
        }
        String resetLabel = translate(resetArmed ? "liminalia.ui.reset_confirm" : "liminalia.ui.reset_category");
        button(graphics, layout.resetButton(), resetLabel, resetArmed, mouseX, mouseY);

        Rect content = layout.content();
        gradient(graphics, translate(current.labelKey()), content.x() + 6, content.y() + 2, false);
        text(graphics, fit(translate(current.descriptionKey()), content.width() - 12),
                content.x() + 6, content.y() + 14, UiPalette.MUTED);
        graphics.fill(content.x(), content.y() + 27, content.right(), content.y() + 28, UiPalette.BORDER);
    }

    void scrollbar(GuiGraphicsExtractor graphics, SettingsLayout layout, int scroll, int rowCount) {
        int visible = layout.visibleRows();
        if (rowCount <= visible) {
            return;
        }
        int trackTop = layout.rowTop();
        int trackHeight = visible * layout.rowHeight();
        int x = layout.content().right() - 4;
        graphics.fill(x, trackTop, x + 3, trackTop + trackHeight, UiPalette.TRACK);
        int thumbHeight = Math.max(10, trackHeight * visible / rowCount);
        int travel = trackHeight - thumbHeight;
        int thumbTop = trackTop + travel * scroll / (rowCount - visible);
        graphics.fill(x, thumbTop, x + 3, thumbTop + thumbHeight, UiPalette.ACCENT);
    }

    void row(GuiGraphicsExtractor graphics, SettingsLayout layout, SettingRow row, int slot, int mouseX, int mouseY) {
        Rect area = layout.row(slot);
        int left = area.x() + 6;
        int y = area.y();
        int labelWidth = layout.controlX() - left - 8;
        if (row instanceof SettingRow.Header(var headerKey)) {
            text(graphics, fit(translate(HEADER_PREFIX + headerKey), area.width() - 12), left, y + 9, UiPalette.ACCENT);
            graphics.fill(area.x(), y + area.height() - 1, area.right(), y + area.height(), UiPalette.BORDER);
            return;
        }
        if (row instanceof SettingRow.Info(var infoKey, var arguments)) {
            String message = Component.translatable(INFO_PREFIX + infoKey, arguments.toArray()).getString();
            text(graphics, fit(message, area.width() - 12), left, y + 9, UiPalette.MUTED);
            return;
        }
        if (area.contains(mouseX, mouseY)) {
            graphics.fill(area.x(), area.y(), area.right(), area.bottom(), UiPalette.ROW_HOVER);
        }
        if (row instanceof SettingRow.ListEntry entry) {
            text(graphics, fit(entry.value(), labelWidth), left, y + 9, UiPalette.TEXT);
            return;
        }
        text(graphics, fit(translate(LABEL_PREFIX + row.key()), labelWidth), left, y + 4, UiPalette.TEXT);
        String description = describe(row.key());
        if (!description.isEmpty()) {
            text(graphics, fit(description, labelWidth), left, y + 15, UiPalette.MUTED);
        }
        switch (row) {
            case SettingRow.Numeric numeric -> bar(graphics, layout.bar(slot), numeric);
            case SettingRow.TextField field -> swatch(graphics, layout, slot, field);
            default -> {
            }
        }
    }

    private void bar(GuiGraphicsExtractor graphics, Rect rect, SettingRow.Numeric numeric) {
        graphics.fill(rect.x(), rect.y(), rect.right(), rect.bottom(), UiPalette.BORDER);
        graphics.fill(rect.x() + 1, rect.y() + 1, rect.right() - 1, rect.bottom() - 1, UiPalette.TRACK);
        int filled = (int) Math.round((rect.width() - 2) * numeric.fraction());
        graphics.fill(rect.x() + 1, rect.y() + 1, rect.x() + 1 + filled, rect.bottom() - 1, UiPalette.ENTRY_ACTIVE);
        centered(graphics, rect, numeric.display(), UiPalette.TEXT);
    }

    private void swatch(GuiGraphicsExtractor graphics, SettingsLayout layout, int slot, SettingRow.TextField field) {
        if (!field.rule().color()) {
            return;
        }
        OptionalInt rgb = ColorUtil.parseRgb(field.get().get());
        int x = layout.controlX();
        int y = layout.rowY(slot) + 7;
        graphics.fill(x, y, x + 12, y + 12, UiPalette.BORDER);
        graphics.fill(x + 1, y + 1, x + 11, y + 11, rgb.isPresent() ? 0xFF000000 | rgb.getAsInt() : UiPalette.TRACK);
    }

    private void entry(GuiGraphicsExtractor graphics, Rect rect, SettingsCategory category, boolean active,
                       int mouseX, int mouseY) {
        if (active) {
            graphics.fill(rect.x(), rect.y(), rect.right(), rect.bottom(), UiPalette.ENTRY_ACTIVE);
            graphics.fill(rect.x(), rect.y(), rect.x() + 2, rect.bottom(), UiPalette.ACCENT);
        } else if (rect.contains(mouseX, mouseY)) {
            graphics.fill(rect.x(), rect.y(), rect.right(), rect.bottom(), UiPalette.ROW_HOVER);
        }
        String label = fit(translate(category.labelKey()), rect.width() - 12);
        text(graphics, label, rect.x() + 8, rect.y() + (rect.height() - font.lineHeight) / 2 + 1,
                active ? UiPalette.TEXT : UiPalette.MUTED);
    }

    private void button(GuiGraphicsExtractor graphics, Rect rect, String label, boolean filled, int mouseX, int mouseY) {
        boolean hover = rect.contains(mouseX, mouseY);
        if (filled) {
            graphics.fill(rect.x(), rect.y(), rect.right(), rect.bottom(), hover ? UiPalette.ACCENT_HOVER : UiPalette.ACCENT);
        } else {
            graphics.fill(rect.x(), rect.y(), rect.right(), rect.bottom(), UiPalette.BORDER);
            graphics.fill(rect.x() + 1, rect.y() + 1, rect.right() - 1, rect.bottom() - 1,
                    hover ? UiPalette.BUTTON_HOVER : UiPalette.TRACK);
        }
        centered(graphics, rect, fit(label, rect.width() - 6), filled ? UiPalette.ACCENT_TEXT : UiPalette.TEXT);
    }

    private void centered(GuiGraphicsExtractor graphics, Rect rect, String value, int color) {
        int x = rect.centerX() - width(value) / 2;
        int y = rect.y() + (rect.height() - font.lineHeight) / 2 + 1;
        text(graphics, value, x, y, color);
    }

    private void gradient(GuiGraphicsExtractor graphics, String value, int x, int y, boolean bold) {
        int length = value.length();
        for (int index = 0; index < length; index++) {
            int color = 0xFF000000 | ColorUtil.mix(UiPalette.PRIMARY, UiPalette.SECONDARY,
                    length == 1 ? 0.0F : (float) index / (length - 1));
            int offset = font.width(styled(value.substring(0, index), bold));
            graphics.text(font, styled(String.valueOf(value.charAt(index)), bold), x + offset, y, color, false);
        }
    }

    private static Component styled(String value, boolean bold) {
        MutableComponent component = Component.literal(value);
        return bold ? component.withStyle(ChatFormatting.BOLD) : component;
    }

    private void text(GuiGraphicsExtractor graphics, String value, int x, int y, int color) {
        graphics.text(font, Component.literal(value), x, y, color, false);
    }

    private int width(String value) {
        return font.width(Component.literal(value));
    }

    private String fit(String value, int maxWidth) {
        return TextFit.fit(value, maxWidth, this::width);
    }

    private static String translate(String key) {
        return Component.translatable(key).getString();
    }

    private static String describe(String key) {
        String descriptionKey = DESCRIPTION_PREFIX + key;
        return Language.getInstance().has(descriptionKey) ? Language.getInstance().getOrDefault(descriptionKey) : "";
    }
}
