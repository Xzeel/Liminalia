/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

public final class TitleLayout {
    private static final float MARGIN = 4.0F;

    private TitleLayout() {
    }

    public record Line(int width, int height, float scale) {
        public static final Line NONE = new Line(0, 0, 0.0F);

        boolean present() {
            return width > 0 && scale > 0.0F;
        }
    }

    public record Placement(float centerX, float centerY, float scale) {
    }

    public record Result(Placement badge, Placement title, Placement subtitle, Placement counter) {
    }

    public record Lines(Line badge, Line title, Line subtitle, Line counter) {
    }

    public static Result compute(int screenWidth, int screenHeight, float xPosition, float yPosition, Lines lines) {
        Line badge = lines.badge();
        Line title = lines.title();
        Line subtitle = lines.subtitle();
        Line counter = lines.counter();
        float fit = fit(screenWidth, badge, title, subtitle, counter);
        float badgeScale = badge.scale() * fit;
        float titleScale = title.scale() * fit;
        float subtitleScale = subtitle.scale() * fit;
        float counterScale = counter.scale() * fit;

        float titleHeight = title.height() * titleScale;
        float gap = 2.0F * titleScale;
        float centerX = xPosition * screenWidth;
        float titleY = yPosition * screenHeight;
        float badgeY = titleY - titleHeight / 2.0F - gap - badge.height() * badgeScale / 2.0F;
        float subtitleY = titleY + titleHeight / 2.0F + gap + subtitle.height() * subtitleScale / 2.0F;
        float belowTitle = subtitle.present()
                ? subtitleY + subtitle.height() * subtitleScale / 2.0F
                : titleY + titleHeight / 2.0F;
        float counterY = belowTitle + gap + counter.height() * counterScale / 2.0F;

        float top = titleY - titleHeight / 2.0F;
        float bottom = belowTitle;
        if (badge.present()) {
            top = badgeY - badge.height() * badgeScale / 2.0F;
        }
        if (counter.present()) {
            bottom = counterY + counter.height() * counterScale / 2.0F;
        }
        float shift = 0.0F;
        if (bottom > screenHeight - MARGIN) {
            shift = screenHeight - MARGIN - bottom;
        }
        if (top + shift < MARGIN) {
            shift = MARGIN - top;
        }

        return new Result(
                badge.present() ? place(badge, badgeScale, centerX, badgeY + shift, screenWidth) : null,
                place(title, titleScale, centerX, titleY + shift, screenWidth),
                subtitle.present() ? place(subtitle, subtitleScale, centerX, subtitleY + shift, screenWidth) : null,
                counter.present() ? place(counter, counterScale, centerX, counterY + shift, screenWidth) : null);
    }

    private static float fit(int screenWidth, Line... lines) {
        float widest = 0.0F;
        for (Line line : lines) {
            if (line.present()) {
                widest = Math.max(widest, line.width() * line.scale());
            }
        }
        float available = Math.max(1.0F, screenWidth - 2.0F * MARGIN);
        return widest > available ? available / widest : 1.0F;
    }

    private static Placement place(Line line, float scale, float centerX, float centerY, int screenWidth) {
        float half = line.width() * scale / 2.0F;
        float low = MARGIN + half;
        float high = Math.max(low, screenWidth - MARGIN - half);
        return new Placement(Math.clamp(centerX, low, high), centerY, scale);
    }
}
