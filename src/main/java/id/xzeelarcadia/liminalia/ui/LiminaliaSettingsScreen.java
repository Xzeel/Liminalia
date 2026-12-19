/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui;

import com.mojang.blaze3d.platform.InputConstants;
import id.xzeelarcadia.liminalia.compat.GameCompat;
import id.xzeelarcadia.liminalia.config.ConfigManager;
import id.xzeelarcadia.liminalia.ui.model.Rect;
import id.xzeelarcadia.liminalia.ui.model.RowFlow;
import id.xzeelarcadia.liminalia.ui.model.SettingRow;
import id.xzeelarcadia.liminalia.ui.model.SettingsCatalog;
import id.xzeelarcadia.liminalia.ui.model.SettingsCategory;
import id.xzeelarcadia.liminalia.ui.model.SettingsLayout;
import id.xzeelarcadia.liminalia.ui.model.UiActions;
import id.xzeelarcadia.liminalia.util.TextUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

final class LiminaliaSettingsScreen extends Screen {
    private static final int CONTROL_HEIGHT = 20;
    private static final int STEP_WIDTH = 18;
    private static final int SWATCH_WIDTH = 16;
    private static final int ADD_WIDTH = 44;

    private record BarHit(Rect rect, SettingRow.Numeric row) {
    }

    private final SettingsSession session;
    private final ConfigManager manager;
    private final UiActions actions;
    private final SettingsCatalog catalog;
    private final List<BarHit> bars = new ArrayList<>();
    private SettingsLayout layout = SettingsLayout.compute(0, 0, SettingsCategory.values().length, 1);
    private SettingsPainter painter;
    private List<SettingRow> rows = List.of();
    private List<RowText> texts = List.of();
    private List<RowFlow.Placed> placed = List.of();
    private List<String> description = List.of();
    private int maxScroll;
    private int totalHeight;

    LiminaliaSettingsScreen(SettingsSession session, ConfigManager manager, UiActions actions) {
        super(Component.translatable("liminalia.config.title"));
        this.session = session;
        this.manager = manager;
        this.actions = actions;
        this.catalog = new SettingsCatalog(manager, actions, this::rebuild, this::onClose);
    }

    @Override
    protected void init() {
        painter = new SettingsPainter(font);
        int categoryCount = SettingsCategory.values().length;
        SettingsLayout base = SettingsLayout.compute(width, height, categoryCount, 1);
        description = painter.wrapDescription(session.category(), base);
        layout = description.size() <= 1 ? base : SettingsLayout.compute(width, height, categoryCount, description.size());
        rows = catalog.rows(session.category());
        texts = rows.stream().map(row -> painter.measure(row, layout)).toList();
        int[] heights = texts.stream().mapToInt(RowText::height).toArray();
        totalHeight = Arrays.stream(heights).sum();
        maxScroll = RowFlow.maxScroll(heights, layout.rowAreaHeight());
        session.clampScroll(maxScroll);
        placed = RowFlow.place(heights, session.scroll(), layout.rowTop(), layout.rowAreaHeight());
        bars.clear();
        for (RowFlow.Placed item : placed) {
            addControls(rows.get(item.index()), item.y());
        }
    }

    @Override
    public void onClose() {
        manager.save();
        GameCompat.setScreen(minecraft, session.parent());
    }

    @NullMarked
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        painter.frame(graphics, layout, session.category(), description, mouseX, mouseY, session.resetArmed());
        Rect content = layout.content();
        graphics.enableScissor(content.x(), layout.rowTop(), content.right(), content.bottom());
        for (RowFlow.Placed item : placed) {
            painter.row(graphics, layout, rows.get(item.index()), texts.get(item.index()), item.y(), mouseX, mouseY);
        }
        graphics.disableScissor();
        painter.scrollbar(graphics, layout, session.scroll(), maxScroll, totalHeight);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @NullMarked
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && handleClick(event.x(), event.y())) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @NullMarked
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0.0 && session.scrollBy((int) -Math.signum(scrollY), maxScroll)) {
            rebuild();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void playClick() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 1.0F));
    }

    private boolean handleClick(double pointerX, double pointerY) {
        if (layout.doneButton().contains(pointerX, pointerY)) {
            playClick();
            onClose();
            return true;
        }
        if (layout.resetButton().contains(pointerX, pointerY)) {
            playClick();
            resetCategory();
            return true;
        }
        SettingsCategory[] categories = SettingsCategory.values();
        for (int index = 0; index < categories.length; index++) {
            if (layout.entry(index).contains(pointerX, pointerY)) {
                playClick();
                session.select(categories[index]);
                rebuild();
                return true;
            }
        }
        for (BarHit bar : bars) {
            if (bar.rect().contains(pointerX, pointerY)) {
                playClick();
                bar.row().setFraction((pointerX - bar.rect().x()) / bar.rect().width());
                rebuild();
                return true;
            }
        }
        return false;
    }

    private void resetCategory() {
        if (session.resetArmed()) {
            catalog.resetCategory(session.category());
            session.disarmReset();
        } else {
            session.armReset();
        }
        rebuild();
    }

    private void rebuild() {
        GameCompat.setScreen(minecraft, new LiminaliaSettingsScreen(session, manager, actions));
    }

    private void addControls(SettingRow row, int rowY) {
        int controlX = layout.controlX();
        int controlWidth = layout.controlWidth();
        int y = rowY + 3;
        switch (row) {
            case SettingRow.Toggle toggle -> addButton(onOff(toggle.get().getAsBoolean()), controlX, y, controlWidth, () -> {
                toggle.flip();
                rebuild();
            });
            case SettingRow.Choice<?> choice -> addButton(choiceLabel(choice.get().get()), controlX, y, controlWidth, () -> {
                choice.cycle();
                rebuild();
            });
            case SettingRow.Numeric numeric -> addNumeric(numeric, rowY, y);
            case SettingRow.TextField field -> addText(field, y);
            case SettingRow.Action action -> addAction(action, y);
            case SettingRow.ListInput input -> addListInput(input, y);
            case SettingRow.ListEntry entry -> addButton(Component.translatable("liminalia.ui.remove"),
                    controlX + controlWidth - ADD_WIDTH - 16, y, ADD_WIDTH + 16, () -> {
                        entry.remove().run();
                        rebuild();
                    });
            case SettingRow.Header _, SettingRow.Info _, SettingRow.Spacer _ -> {
            }
        }
    }

    private void addNumeric(SettingRow.Numeric numeric, int rowY, int y) {
        int controlX = layout.controlX();
        addButton(Component.literal("-"), controlX, y, STEP_WIDTH, () -> {
            numeric.step(-1);
            rebuild();
        });
        addButton(Component.literal("+"), controlX + layout.controlWidth() - STEP_WIDTH, y, STEP_WIDTH, () -> {
            numeric.step(1);
            rebuild();
        });
        bars.add(new BarHit(layout.bar(rowY), numeric));
    }

    private void addText(SettingRow.TextField field, int y) {
        int offset = field.rule().color() ? SWATCH_WIDTH : 0;
        EditBox box = new EditBox(font, layout.controlX() + offset, y, layout.controlWidth() - offset,
                CONTROL_HEIGHT, Component.empty());
        box.setValue(field.get().get());
        box.setResponder(value -> box.setTextColor(field.apply(value) ? UiPalette.VALID : UiPalette.INVALID));
        addRenderableWidget(box);
    }

    private void addAction(SettingRow.Action action, int y) {
        Button button = Button.builder(Component.translatable(action.buttonKey()), _ -> action.run().run())
                .pos(layout.controlX(), y)
                .size(layout.controlWidth(), CONTROL_HEIGHT)
                .build();
        button.active = action.enabled().getAsBoolean();
        addRenderableWidget(button);
    }

    private void addListInput(SettingRow.ListInput input, int y) {
        int boxWidth = layout.controlWidth() - ADD_WIDTH - 4;
        EditBox box = new EditBox(font, layout.controlX(), y, boxWidth, CONTROL_HEIGHT, Component.empty());
        addRenderableWidget(box);
        addButton(Component.translatable("liminalia.ui.add"), layout.controlX() + boxWidth + 4, y, ADD_WIDTH, () -> {
            if (input.list().add(box.getValue())) {
                rebuild();
            } else {
                box.setTextColor(UiPalette.INVALID);
            }
        });
    }

    private void addButton(Component label, int x, int y, int buttonWidth, Runnable action) {
        addRenderableWidget(Button.builder(label, _ -> action.run())
                .pos(x, y)
                .size(buttonWidth, CONTROL_HEIGHT)
                .build());
    }

    private static Component onOff(boolean value) {
        return Component.translatable(value ? "liminalia.ui.on" : "liminalia.ui.off")
                .withColor(value ? UiPalette.ON : UiPalette.OFF);
    }

    private static Component choiceLabel(Enum<?> value) {
        return Component.literal(TextUtil.prettify(value.name().toLowerCase(Locale.ROOT)));
    }
}
