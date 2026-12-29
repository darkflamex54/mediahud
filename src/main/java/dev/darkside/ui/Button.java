package dev.darkside.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** A clickable box. Lights up while "selected" is true. */
final class Button extends Control {
    private final Supplier<String> label;
    private final BooleanSupplier selected;
    private final Runnable action;

    Button(int x, int y, int w, int h, Supplier<String> label, BooleanSupplier selected, Runnable action) {
        super(x, y, w, h, label.get());
        this.label = label;
        this.selected = selected;
        this.action = action;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        background(g);
        boolean on = selected.getAsBoolean();
        if (on) Theme.box(g, getX(), getY(), getWidth(), getHeight(), Theme.ACCENT);
        g.centeredText(font(), label.get(), getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2,
                on ? 0xFFFFFFFF : Theme.TEXT);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
    }
}
