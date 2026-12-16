/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.ParticleStyle;
import id.xzeelarcadia.liminalia.config.RevealStyle;
import id.xzeelarcadia.liminalia.config.TitleSettings;
import id.xzeelarcadia.liminalia.effect.AccentParticleHandler;
import id.xzeelarcadia.liminalia.util.ColorUtil;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NullMarked;

public final class TitleRenderer implements HudElement {
    private static final int MINIMUM_VISIBLE_ALPHA = 8;
    private static final float BADGE_SCALE_RATIO = 0.45F;
    private static final float COUNTER_SCALE_RATIO = 0.4F;
    private static final float MIN_SMALL_SCALE = 0.5F;
    private static final float COUNTER_ALPHA = 0.85F;
    private static final int CARET_BLINK_TICKS = 6;

    private final TitleManager titles;
    private final AccentParticleHandler particles;
    private Title burstFor;

    public TitleRenderer(TitleManager titles, AccentParticleHandler particles) {
        this.titles = titles;
        this.particles = particles;
    }

    @NullMarked
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        float partialTick = client.isPaused() ? 0.0F : deltaTracker.getGameTimeDeltaPartialTick(true);
        Title title = titles.current();
        if (title != null) {
            drawTitle(graphics, client.font, title, titles.age() + partialTick);
        }
        particles.forEachVisible(partialTick, (x, y, alpha, rgb, style) -> drawParticle(graphics, x, y, alpha, rgb, style));
    }

    private void drawTitle(GuiGraphicsExtractor graphics, Font font, Title title, float age) {
        float alpha = title.animation().alphaAt(age);
        TitleEffects effects = title.effects();
        TitleEcho echo = effects.echo();
        boolean echoing = echo != null && !echo.layersAt(title.animation(), age).isEmpty();
        if (Math.round(alpha * 255.0F) < MINIMUM_VISIBLE_ALPHA && !echoing) {
            return;
        }
        TitleSettings settings = title.settings();
        float titleScale = settings.scale * title.scaleMultiplier();
        TitleLayout.Lines lines = new TitleLayout.Lines(
                title.badge().isEmpty() ? TitleLayout.Line.NONE
                        : line(font, title.badge(), Math.max(MIN_SMALL_SCALE, titleScale * BADGE_SCALE_RATIO)),
                line(font, title.name(), titleScale),
                title.subtitle().isEmpty() ? TitleLayout.Line.NONE
                        : line(font, title.subtitle(), titleScale * settings.subtitleScale),
                title.counter().isEmpty() ? TitleLayout.Line.NONE
                        : line(font, title.counter(), Math.max(MIN_SMALL_SCALE, titleScale * COUNTER_SCALE_RATIO)));
        TitleLayout.Result layout = TitleLayout.compute(graphics.guiWidth(), graphics.guiHeight(),
                settings.xPosition, settings.yPosition, lines);
        Slide.Offset offset = effects.slide().offsetAt(age, graphics.guiWidth(), graphics.guiHeight());

        spawnParticles(title, lines.title(), layout.title(), age);
        if (settings.background && alpha > 0.0F) {
            drawBackground(graphics, settings, alpha, layout, lines, offset);
        }
        if (echoing) {
            drawEcho(graphics, font, title, layout, lines, offset, age);
        }
        if (Math.round(alpha * 255.0F) >= MINIMUM_VISIBLE_ALPHA) {
            drawMain(graphics, font, title, layout, lines, offset, alpha, age);
        }
    }

    private void drawMain(GuiGraphicsExtractor graphics, Font font, Title title, TitleLayout.Result layout,
                          TitleLayout.Lines lines, Slide.Offset offset, float alpha, float age) {
        TitleSettings settings = title.settings();
        boolean typewriter = settings.revealStyle == RevealStyle.TYPEWRITER;
        int visible = typewriter
                ? TitleReveal.visibleChars(age - title.effects().typingDelay(), settings.typewriterCharsPerTick,
                title.totalChars())
                : title.totalChars();
        int nameLength = title.name().length();
        boolean typing = typewriter && visible < title.totalChars();
        boolean caret = typing && settings.typewriterCaret && (int) (age / CARET_BLINK_TICKS) % 2 == 0;
        int outline = settings.outline ? argb(settings.outlineColor, alpha) : 0;

        if (layout.badge() != null) {
            TextPainter.draw(graphics, font, target(layout.badge(), lines.badge(), offset, 1.0F), title.badge(),
                    TextPainter.Paint.plain(TitleFactory.badgeColor(title.rgb()), alpha, settings.shadow));
        }
        TextPainter.Paint titlePaint = new TextPainter.Paint(title.rgb(), alpha, settings.shadow, outline,
                title.effects().gradient(), nameLength);
        TextPainter.draw(graphics, font, target(layout.title(), lines.title(), offset, 1.0F),
                shown(title.name(), visible, caret && visible < nameLength), titlePaint);
        if (layout.subtitle() != null) {
            String text = shown(title.subtitle(), visible - nameLength, caret && visible >= nameLength);
            TextPainter.draw(graphics, font, target(layout.subtitle(), lines.subtitle(), offset, 1.0F), text,
                    new TextPainter.Paint(TitleFactory.subtitleColor(title.rgb()), alpha, settings.shadow, outline,
                            null, 0));
        }
        if (layout.counter() != null) {
            TextPainter.draw(graphics, font, target(layout.counter(), lines.counter(), offset, 1.0F), title.counter(),
                    TextPainter.Paint.plain(TitleFactory.subtitleColor(title.rgb()), alpha * COUNTER_ALPHA, settings.shadow));
        }
    }

    private void drawEcho(GuiGraphicsExtractor graphics, Font font, Title title, TitleLayout.Result layout,
                          TitleLayout.Lines lines, Slide.Offset offset, float age) {
        for (TitleEcho.Layer layer : title.effects().echo().layersAt(title.animation(), age)) {
            if (Math.round(layer.alpha() * 255.0F) <= 0) {
                continue;
            }
            Slide.Offset shifted = new Slide.Offset(offset.x() + layer.offsetX(), offset.y() + layer.offsetY());
            TextPainter.draw(graphics, font, target(layout.title(), lines.title(), shifted, layer.scale()),
                    title.name(), TextPainter.Paint.plain(title.rgb(), layer.alpha(), false));
            if (layout.subtitle() != null) {
                TextPainter.draw(graphics, font, target(layout.subtitle(), lines.subtitle(), shifted, layer.scale()),
                        title.subtitle(),
                        TextPainter.Paint.plain(TitleFactory.subtitleColor(title.rgb()), layer.alpha(), false));
            }
        }
    }

    private static TextPainter.Target target(TitleLayout.Placement placement, TitleLayout.Line line,
                                             Slide.Offset offset, float boost) {
        return new TextPainter.Target(placement, line, offset.x(), offset.y(), boost);
    }

    private static String shown(String full, int visible, boolean caret) {
        String text = full.substring(0, Math.clamp(visible, 0, full.length()));
        return caret ? text + "_" : text;
    }

    private static TitleLayout.Line line(Font font, String text, float scale) {
        return new TitleLayout.Line(font.width(Component.literal(text)), font.lineHeight, scale);
    }

    private void spawnParticles(Title title, TitleLayout.Line titleLine, TitleLayout.Placement placement, float age) {
        if (burstFor == title || age < title.effects().slide().ticks()) {
            return;
        }
        burstFor = title;
        TitleSettings settings = title.settings();
        if (settings.accentParticles && settings.particleCount > 0) {
            particles.burst(placement.centerX(), placement.centerY(),
                    titleLine.width() * placement.scale() / 2.0F, titleLine.height() * placement.scale() / 2.0F,
                    title.rgb(), settings.particleCount, settings.particleStyle);
        }
    }

    private static void drawBackground(GuiGraphicsExtractor graphics, TitleSettings settings, float alpha,
                                       TitleLayout.Result layout, TitleLayout.Lines lines, Slide.Offset offset) {
        float padX = 6.0F * layout.title().scale();
        float padY = 3.0F * layout.title().scale();
        float left = Float.MAX_VALUE;
        float right = -Float.MAX_VALUE;
        float top = Float.MAX_VALUE;
        float bottom = -Float.MAX_VALUE;
        TitleLayout.Placement[] placements = {layout.badge(), layout.title(), layout.subtitle(), layout.counter()};
        TitleLayout.Line[] measured = {lines.badge(), lines.title(), lines.subtitle(), lines.counter()};
        for (int index = 0; index < placements.length; index++) {
            TitleLayout.Placement placement = placements[index];
            if (placement == null) {
                continue;
            }
            float halfWidth = measured[index].width() * placement.scale() / 2.0F;
            float halfHeight = measured[index].height() * placement.scale() / 2.0F;
            left = Math.min(left, placement.centerX() - halfWidth);
            right = Math.max(right, placement.centerX() + halfWidth);
            top = Math.min(top, placement.centerY() - halfHeight);
            bottom = Math.max(bottom, placement.centerY() + halfHeight);
        }
        graphics.fill(Math.round(left - padX + offset.x()), Math.round(top - padY + offset.y()),
                Math.round(right + padX + offset.x()), Math.round(bottom + padY + offset.y()),
                argb(settings.backgroundColor, alpha * settings.backgroundOpacity));
    }

    private static void drawParticle(GuiGraphicsExtractor graphics, float x, float y, float alpha,
                                     int rgb, ParticleStyle style) {
        int color = ColorUtil.withAlpha(rgb, alpha);
        if (Math.round(alpha * 255.0F) <= 0) {
            return;
        }
        int px = Math.round(x);
        int py = Math.round(y);
        switch (style) {
            case SPARKLE -> {
                graphics.fill(px - 1, py, px + 2, py + 1, color);
                graphics.fill(px, py - 1, px + 1, py + 2, color);
            }
            case DOT -> graphics.fill(px, py, px + 2, py + 2, color);
            case EMBER -> graphics.fill(px, py, px + 1, py + 2, color);
        }
    }

    private static int argb(String hex, float alpha) {
        return ColorUtil.withAlpha(ColorUtil.parseRgb(hex).orElse(0), alpha);
    }
}
