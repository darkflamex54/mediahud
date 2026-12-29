package dev.darkside.ui;

import net.minecraft.client.gui.components.AbstractWidget;

import java.util.function.*;

/** Lays controls out in two columns, left to right. Modules use this to build their page. */
public final class Page {
    private static final int HEIGHT = 20, GAP = 3;

    private final Consumer<AbstractWidget> add;
    private final Runnable rebuild;
    private final int x, y, width;
    private int cell;

    Page(Consumer<AbstractWidget> add, Runnable rebuild, int x, int y, int width) {
        this.add = add;
        this.rebuild = rebuild;
        this.x = x;
        this.y = y;
        this.width = width;
    }

    private int column() {
        return (width - GAP) / 2;
    }

    private int nextX() {
        return x + (cell % 2) * (column() + GAP);
    }

    private int nextY() {
        return y + (cell / 2) * (HEIGHT + GAP);
    }

    /** Start the next control on a fresh row. */
    public void newRow() {
        if (cell % 2 == 1) cell++;
    }

    public void toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
        add.accept(new Toggle(nextX(), nextY(), column(), HEIGHT, label, get, set));
        cell++;
    }

    public void slider(String label, double min, double max, double step,
                       DoubleSupplier get, DoubleConsumer set, DoubleFunction<String> format) {
        add.accept(new Slider(nextX(), nextY(), column(), HEIGHT, label, min, max, step, get, set, format));
        cell++;
    }

    public void button(Supplier<String> label, Runnable action) {
        button(label, () -> false, action);
    }

    public void button(Supplier<String> label, BooleanSupplier selected, Runnable action) {
        add.accept(new Button(nextX(), nextY(), column(), HEIGHT, label, selected, action));
        cell++;
    }

    public void rebuild() {
        rebuild.run();
    }
}
