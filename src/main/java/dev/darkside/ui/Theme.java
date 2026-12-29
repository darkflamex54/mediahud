package dev.darkside.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Theme {
    public static final int PANEL = 0xF2101014;
    public static final int SIDEBAR = 0xFF16161C;
    public static final int CONTROL = 0xFF202028;
    public static final int HOVER = 0xFF2C2C37;
    public static final int ACCENT = 0xFFA45CFF;
    public static final int TEXT = 0xFFF2F2F5;
    public static final int DIM = 0xFF8E8E9A;

    private Theme() {}

    /** A rectangle with slightly rounded corners. */
    public static void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }
}
