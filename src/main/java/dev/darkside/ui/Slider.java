package dev.darkside.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;

/** Click or drag to pick a number. */
final class Slider extends Control {
    private final String label;
    private final double min, max, step;
    private final DoubleSupplier get;
    private final DoubleConsumer set;
    private final DoubleFunction<String> format;

    Slider(int x, int y, int w, int h, String label, double min, double max, double step,
           DoubleSupplier get, DoubleConsumer set, DoubleFunction<String> format) {
        super(x, y, w, h, label);
        this.label = label;
        this.min = min;
        this.max = max;
        this.step = step;
        this.get = get;
        this.set = set;
        this.format = format;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        background(g);
        double value = get.getAsDouble();
        g.text(font(), label, getX() + 6, getY() + 4, Theme.TEXT, false);
        String shown = format.apply(value);
        g.text(font(), shown, getX() + getWidth() - 6 - font().width(shown), getY() + 4, Theme.DIM, false);
        int left = getX() + 6, width = getWidth() - 12, y = getY() + getHeight() - 5;
        double part = Math.max(0, Math.min(1, (value - min) / (max - min)));
        int knob = left + (int) Math.round(part * width);
        g.fill(left, y, left + width, y + 2, 0xFF45454F);
        g.fill(left, y, knob, y + 2, Theme.ACCENT);
        Theme.box(g, knob - 3, y - 2, 6, 6, 0xFFFFFFFF);
    }

    private void pick(double mouseX) {
        double part = Math.max(0, Math.min(1, (mouseX - getX() - 6) / (getWidth() - 12)));
        set.accept(Math.max(min, Math.min(max, min + Math.round(part * (max - min) / step) * step)));
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        pick(event.x());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        pick(event.x());
    }
}
