package dev.darkside.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** A label with an on/off switch. */
final class Toggle extends Control {
    private final String label;
    private final BooleanSupplier get;
    private final Consumer<Boolean> set;

    Toggle(int x, int y, int w, int h, String label, BooleanSupplier get, Consumer<Boolean> set) {
        super(x, y, w, h, label);
        this.label = label;
        this.get = get;
        this.set = set;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        background(g);
        boolean on = get.getAsBoolean();
        g.text(font(), label, getX() + 6, getY() + (getHeight() - 8) / 2, Theme.TEXT, false);
        int x = getX() + getWidth() - 24, y = getY() + (getHeight() - 10) / 2;
        Theme.box(g, x, y, 18, 10, on ? Theme.ACCENT : 0xFF45454F);
        Theme.box(g, on ? x + 9 : x + 1, y + 1, 8, 8, 0xFFFFFFFF);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        set.accept(!get.getAsBoolean());
    }
}
