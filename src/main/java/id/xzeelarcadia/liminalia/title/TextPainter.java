/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.GradientDirection;
import id.xzeelarcadia.liminalia.util.ColorUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class TextPainter {
    private static final int MAX_BANDS = 16;
    private static final float BAND_HEIGHT = 2.0F;

    record Paint(int rgb, float alpha, boolean shadow, int outlineArgb, Gradient gradient, int gradientLength) {
        static Paint plain(int rgb, float alpha, boolean shadow) {
            return new Paint(rgb, alpha, shadow, 0, null, 0);
        }
    }

    record Target(TitleLayout.Placement placement, TitleLayout.Line line, float offsetX, float offsetY, float scaleBoost) {
        float centerX() {
            return placement.centerX() + offsetX;
        }

        float centerY() {
            return placement.centerY() + offsetY;
        }

        float scale() {
            return placement.scale() * scaleBoost;
        }
    }

    private TextPainter() {
    }

    static void draw(GuiGraphicsExtractor graphics, Font font, Target target, String text, Paint paint) {
        if (text.isEmpty()) {
            return;
        }
        Gradient gradient = paint.gradient();
        if (gradient == null) {
            drawRun(graphics, font, target, text, ColorUtil.withAlpha(paint.rgb(), paint.alpha()), paint, true);
        } else if (gradient.direction() == GradientDirection.HORIZONTAL) {
            drawHorizontal(graphics, font, target, text, paint);
        } else {
            drawVertical(graphics, font, target, text, paint);
        }
    }

    private static void drawHorizontal(GuiGraphicsExtractor graphics, Font font, Target target, String text, Paint paint) {
        Gradient gradient = paint.gradient();
        int length = Math.max(paint.gradientLength(), text.length());
        if (paint.outlineArgb() != 0) {
            drawOutline(graphics, font, target, text, paint.outlineArgb());
        }
        for (int index = 0; index < text.length(); index++) {
            int left = font.width(Component.literal(text.substring(0, index))) - target.line().width() / 2;
            int color = ColorUtil.withAlpha(gradient.colorForChar(index, length), paint.alpha());
            graphics.pose().pushMatrix();
            graphics.pose().translate(target.centerX(), target.centerY());
            graphics.pose().scale(target.scale());
            graphics.text(font, Component.literal(String.valueOf(text.charAt(index))),
                    left, -target.line().height() / 2, color, paint.shadow());
            graphics.pose().popMatrix();
        }
    }

    private static void drawVertical(GuiGraphicsExtractor graphics, Font font, Target target, String text, Paint paint) {
        Gradient gradient = paint.gradient();
        float scale = target.scale();
        float width = target.line().width() * scale;
        float height = target.line().height() * scale;
        int bands = Math.clamp(Math.round(height / BAND_HEIGHT), 2, MAX_BANDS);
        float left = target.centerX() - width / 2.0F - 2.0F * scale;
        float right = target.centerX() + width / 2.0F + 2.0F * scale;
        float top = target.centerY() - height / 2.0F;
        float bandHeight = height / bands;
        if (paint.outlineArgb() != 0) {
            drawOutline(graphics, font, target, text, paint.outlineArgb());
        }
        for (int band = 0; band < bands; band++) {
            float bandTop = band == 0 ? top - 2.0F * scale : top + band * bandHeight;
            float bandBottom = band == bands - 1 ? top + height + 2.0F * scale : top + (band + 1) * bandHeight;
            int color = ColorUtil.withAlpha(gradient.colorAt((band + 0.5F) / bands), paint.alpha());
            graphics.enableScissor(Math.round(left), Math.round(bandTop), Math.round(right), Math.round(bandBottom));
            drawRun(graphics, font, target, text, color, paint, false);
            graphics.disableScissor();
        }
    }

    private static void drawRun(GuiGraphicsExtractor graphics, Font font, Target target, String text,
                                int argb, Paint paint, boolean withOutline) {
        if (withOutline && paint.outlineArgb() != 0) {
            drawOutline(graphics, font, target, text, paint.outlineArgb());
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(target.centerX(), target.centerY());
        graphics.pose().scale(target.scale());
        graphics.text(font, Component.literal(text), -target.line().width() / 2, -target.line().height() / 2,
                argb, paint.shadow());
        graphics.pose().popMatrix();
    }

    private static void drawOutline(GuiGraphicsExtractor graphics, Font font, Target target, String text, int argb) {
        Component component = Component.literal(text);
        graphics.pose().pushMatrix();
        graphics.pose().translate(target.centerX(), target.centerY());
        graphics.pose().scale(target.scale());
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                if (offsetX != 0 || offsetY != 0) {
                    graphics.text(font, component, -target.line().width() / 2 + offsetX,
                            -target.line().height() / 2 + offsetY, argb, false);
                }
            }
        }
        graphics.pose().popMatrix();
    }
}
