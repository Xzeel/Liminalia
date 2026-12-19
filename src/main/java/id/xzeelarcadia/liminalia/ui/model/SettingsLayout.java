/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

public record SettingsLayout(Rect panel, Rect sidebar, Rect doneButton, Rect resetButton, Rect content,
                             int entriesTop, int entryHeight, int rowTop, int controlX, int controlWidth) {
    public static final int LINE_HEIGHT = 10;
    public static final int MIN_ROW_HEIGHT = 26;

    private static final int MARGIN = 4;
    private static final int MAX_PANEL_WIDTH = 560;
    private static final int MAX_PANEL_HEIGHT = 300;
    private static final int HEADER_HEIGHT = 34;
    private static final int PADDING = 8;
    private static final int BUTTON_HEIGHT = 16;
    private static final int SCROLLBAR_GUTTER = 8;
    private static final int TEXT_INSET = 6;

    public static SettingsLayout compute(int screenWidth, int screenHeight, int categoryCount, int descriptionLines) {
        int panelWidth = Math.clamp(screenWidth - MARGIN * 2, 1, MAX_PANEL_WIDTH);
        int panelHeight = Math.clamp(screenHeight - MARGIN * 2, 1, MAX_PANEL_HEIGHT);
        Rect panel = new Rect((screenWidth - panelWidth) / 2, (screenHeight - panelHeight) / 2, panelWidth, panelHeight);

        int sidebarWidth = Math.clamp(panelWidth / 4, 70, 124);
        Rect sidebar = new Rect(panel.x(), panel.y(), sidebarWidth, panelHeight);
        Rect done = new Rect(sidebar.x() + PADDING, sidebar.y() + HEADER_HEIGHT - 6, sidebarWidth - PADDING * 2, BUTTON_HEIGHT + 2);
        Rect reset = new Rect(done.x(), panel.bottom() - PADDING - BUTTON_HEIGHT, done.width(), BUTTON_HEIGHT);

        int entriesTop = done.bottom() + PADDING;
        int available = reset.y() - PADDING / 2 - entriesTop;
        int entryHeight = Math.clamp(available / Math.max(1, categoryCount), 10, BUTTON_HEIGHT + 1);

        int contentX = sidebar.right() + PADDING;
        Rect content = new Rect(contentX, panel.y() + PADDING, panel.right() - contentX - PADDING, panelHeight - PADDING * 2);
        int rowTop = content.y() + HEADER_HEIGHT + (Math.max(1, descriptionLines) - 1) * LINE_HEIGHT;
        int preferredControlWidth = content.width() / 5 * 2;
        int controlWidth = Math.clamp(preferredControlWidth, 90, 170);
        int controlX = content.right() - controlWidth - 8;
        return new SettingsLayout(panel, sidebar, done, reset, content, entriesTop, entryHeight,
                rowTop, controlX, controlWidth);
    }

    public Rect entry(int index) {
        return new Rect(sidebar.x() + 4, entriesTop + index * entryHeight, sidebar.width() - 8, entryHeight);
    }

    public Rect row(int y, int height) {
        return new Rect(content.x(), y, content.width() - SCROLLBAR_GUTTER, height - 2);
    }

    public Rect bar(int y) {
        return new Rect(controlX + 20, y + 3, controlWidth - 40, 20);
    }

    public int rowAreaHeight() {
        return Math.max(1, content.bottom() - rowTop);
    }

    public int separatorY() {
        return rowTop - 7;
    }

    public int textWidth() {
        return content.width() - SCROLLBAR_GUTTER - TEXT_INSET * 2;
    }

    public int labelWidth() {
        return controlX - content.x() - TEXT_INSET - 8;
    }

    public int textX() {
        return content.x() + TEXT_INSET;
    }
}
