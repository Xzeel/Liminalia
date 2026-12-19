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
import id.xzeelarcadia.liminalia.util.TextWrap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.OptionalInt;

final class SettingsPainter {
    private static final String LABEL_PREFIX = "liminalia.config.option.";
    private static final String DESCRIPTION_PREFIX = "liminalia.config.desc.";
    private static final String HEADER_PREFIX = "liminalia.config.header.";
    private static final String INFO_PREFIX = "liminalia.config.info.";
    private static final int LINE = SettingsLayout.LINE_HEIGHT;
    private static final int HEADER_ROW_HEIGHT = 29;

    private final Font font;

    SettingsPainter(Font font) {
        this.font = font;
    }

    List<String> wrapDescription(SettingsCategory category, SettingsLayout base) {
        return wrap(translate(category.descriptionKey()), base.content().width() - 12);
    }

    RowText measure(SettingRow row, SettingsLayout layout) {
        int fullWidth = layout.textWidth();
        int labelWidth = layout.labelWidth();
        return switch (row) {
            case SettingRow.Header _ -> {
                List<String> lines = wrap(translate(HEADER_PREFIX + row.key()), fullWidth);
                yield new RowText(lines, List.of(), HEADER_ROW_HEIGHT + (lines.size() - 1) * LINE);
            }
            case SettingRow.Info(_, var arguments) -> {
                String message = Component.translatable(INFO_PREFIX + row.key(), arguments.toArray()).getString();
                List<String> lines = wrap(message, fullWidth);
                yield new RowText(lines, List.of(), lines.size() * LINE);
            }
            case SettingRow.Spacer _ -> new RowText(List.of(), List.of(), LINE);
            case SettingRow.ListEntry entry -> {
                List<String> lines = wrap(entry.value(), labelWidth);
                yield new RowText(lines, List.of(), Math.max(SettingsLayout.MIN_ROW_HEIGHT, 16 + lines.size() * LINE));
            }
            default -> {
                List<String> title = wrap(translate(LABEL_PREFIX + row.key()), labelWidth);
                String description = describe(row.key());
                List<String> body = description.isEmpty() ? List.of() : wrap(description, labelWidth);
                int top = 4 + title.size() * LINE;
                int bottom = body.isEmpty() ? top + 2 : top + 2 + body.size() * LINE;
                yield new RowText(title, body, Math.max(SettingsLayout.MIN_ROW_HEIGHT, bottom));
            }
        };
    }

    void frame(GuiGraphicsExtractor graphics, SettingsLayout layout, SettingsCategory current,
               List<String> description, int mouseX, int mouseY, boolean resetArmed) {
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
        lines(graphics, description, content.x() + 6, content.y() + 14, UiPalette.MUTED);
        graphics.fill(content.x(), layout.separatorY(), content.right(), layout.separatorY() + 1, UiPalette.BORDER);
    }

    void scrollbar(GuiGraphicsExtractor graphics, SettingsLayout layout, int scroll, int maxScroll, int totalHeight) {
        if (maxScroll <= 0) {
            return;
        }
        int trackHeight = layout.rowAreaHeight();
        int x = layout.content().right() - 4;
        graphics.fill(x, layout.rowTop(), x + 3, layout.rowTop() + trackHeight, UiPalette.TRACK);
        int thumbHeight = Math.clamp((long) trackHeight * trackHeight / Math.max(1, totalHeight), 10, trackHeight);
        int travel = trackHeight - thumbHeight;
        int thumbTop = layout.rowTop() + travel * scroll / maxScroll;
        graphics.fill(x, thumbTop, x + 3, thumbTop + thumbHeight, UiPalette.ACCENT);
    }

    void row(GuiGraphicsExtractor graphics, SettingsLayout layout, SettingRow row, RowText text, int y,
             int mouseX, int mouseY) {
        Rect area = layout.row(y, text.height());
        int left = layout.textX();
        switch (row) {
            case SettingRow.Header _ -> {
                lines(graphics, text.title(), left, y + 9, UiPalette.ACCENT);
                graphics.fill(area.x(), area.bottom() - 1, area.right(), area.bottom(), UiPalette.BORDER);
            }
            case SettingRow.Info _ -> lines(graphics, text.title(), left, y, UiPalette.MUTED);
            case SettingRow.Spacer _ -> {
            }
            case SettingRow.ListEntry _ -> {
                hover(graphics, area, mouseX, mouseY);
                lines(graphics, text.title(), left, y + 9, UiPalette.TEXT);
            }
            default -> {
                hover(graphics, area, mouseX, mouseY);
                lines(graphics, text.title(), left, y + 4, UiPalette.TEXT);
                lines(graphics, text.body(), left, y + 5 + text.title().size() * LINE, UiPalette.MUTED);
                switch (row) {
                    case SettingRow.Numeric numeric -> bar(graphics, layout.bar(y), numeric);
                    case SettingRow.TextField field -> swatch(graphics, layout, y, field);
                    default -> {
                    }
                }
            }
        }
    }

    private void hover(GuiGraphicsExtractor graphics, Rect area, int mouseX, int mouseY) {
        if (area.contains(mouseX, mouseY)) {
            graphics.fill(area.x(), area.y(), area.right(), area.bottom(), UiPalette.ROW_HOVER);
        }
    }

    private void lines(GuiGraphicsExtractor graphics, List<String> lines, int x, int y, int color) {
        for (int index = 0; index < lines.size(); index++) {
            text(graphics, lines.get(index), x, y + index * LINE, color);
        }
    }

    private void bar(GuiGraphicsExtractor graphics, Rect rect, SettingRow.Numeric numeric) {
        graphics.fill(rect.x(), rect.y(), rect.right(), rect.bottom(), UiPalette.BORDER);
        graphics.fill(rect.x() + 1, rect.y() + 1, rect.right() - 1, rect.bottom() - 1, UiPalette.TRACK);
        int filled = (int) Math.round((rect.width() - 2) * numeric.fraction());
        graphics.fill(rect.x() + 1, rect.y() + 1, rect.x() + 1 + filled, rect.bottom() - 1, UiPalette.ENTRY_ACTIVE);
        centered(graphics, rect, numeric.display(), UiPalette.TEXT);
    }

    private void swatch(GuiGraphicsExtractor graphics, SettingsLayout layout, int rowY, SettingRow.TextField field) {
        if (!field.rule().color()) {
            return;
        }
        OptionalInt rgb = ColorUtil.parseRgb(field.get().get());
        int x = layout.controlX();
        int y = rowY + 7;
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

    private List<String> wrap(String value, int maxWidth) {
        return TextWrap.wrap(value, maxWidth, this::width);
    }

    private static String translate(String key) {
        return Component.translatable(key).getString();
    }

    private static String describe(String key) {
        String descriptionKey = DESCRIPTION_PREFIX + key;
        return Language.getInstance().has(descriptionKey) ? Language.getInstance().getOrDefault(descriptionKey) : "";
    }
}
