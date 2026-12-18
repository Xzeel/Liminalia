/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

public record SettingsLayout(Rect panel, Rect sidebar, Rect doneButton, Rect resetButton, Rect content,
                             int entriesTop, int entryHeight, int rowTop, int rowHeight, int visibleRows,
                             int controlX, int controlWidth) {
    private static final int MARGIN = 4;
    private static final int MAX_PANEL_WIDTH = 560;
    private static final int MAX_PANEL_HEIGHT = 300;
    private static final int HEADER_HEIGHT = 34;
    private static final int PADDING = 8;
    private static final int ROW_HEIGHT = 26;
    private static final int BUTTON_HEIGHT = 16;

    public static SettingsLayout compute(int screenWidth, int screenHeight, int categoryCount) {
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
        int rowTop = content.y() + HEADER_HEIGHT;
        int visibleRows = Math.max(1, (content.bottom() - rowTop) / ROW_HEIGHT);
        int preferredControlWidth = content.width() / 5 * 2;
        int controlWidth = Math.clamp(preferredControlWidth, 90, 170);
        int controlX = content.right() - controlWidth - 8;
        return new SettingsLayout(panel, sidebar, done, reset, content, entriesTop, entryHeight,
                rowTop, ROW_HEIGHT, visibleRows, controlX, controlWidth);
    }

    public Rect entry(int index) {
        return new Rect(sidebar.x() + 4, entriesTop + index * entryHeight, sidebar.width() - 8, entryHeight);
    }

    public Rect row(int slot) {
        return new Rect(content.x(), rowY(slot), content.width() - 8, rowHeight - 2);
    }

    public Rect bar(int slot) {
        return new Rect(controlX + 20, rowY(slot) + 3, controlWidth - 40, 20);
    }

    public int rowY(int slot) {
        return rowTop + slot * rowHeight;
    }
}
