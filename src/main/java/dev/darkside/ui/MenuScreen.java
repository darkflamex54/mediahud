package dev.darkside.ui;

import dev.darkside.Darkside;
import dev.darkside.Module;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The mod menu: modules down the left, their settings on the right. */
public final class MenuScreen extends Screen {
    private static final int WIDTH = 370, HEIGHT = 228, SIDE = 96, HEADER = 26;
    private static int selected;
    private int left, top;

    public MenuScreen() {
        super(Component.literal("Darkside"));
    }

    public MenuScreen(int module) {
        this();
        selected = module;
    }

    @Override
    protected void init() {
        left = (this.width - WIDTH) / 2;
        top = (this.height - HEIGHT) / 2;
        for (int i = 0; i < Darkside.MODULES.size(); i++) {
            int index = i;
            addRenderableWidget(new Button(left + 6, top + HEADER + 4 + i * 23, SIDE - 12, 20,
                    () -> Darkside.MODULES.get(index).name(), () -> selected == index, () -> {
                Darkside.MODULES.get(selected).save();
                selected = index;
                rebuildWidgets();
            }));
        }
        addRenderableWidget(new Button(left + 6, top + HEIGHT - 24, SIDE - 12, 18, () -> "Close", () -> false,
                this::onClose));
        Module module = Darkside.MODULES.get(selected);
        module.build(new Page(this::addRenderableWidget, this::rebuildWidgets,
                left + SIDE + 7, top + HEADER + 4, WIDTH - SIDE - 14));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Theme.box(g, left, top, WIDTH, HEIGHT, Theme.PANEL);
        g.fill(left, top + 2, left + SIDE, top + HEIGHT - 2, Theme.SIDEBAR);
        g.fill(left + SIDE, top + HEADER - 2, left + WIDTH - 6, top + HEADER - 1, Theme.ACCENT);
        g.centeredText(this.font, "DARKSIDE", left + SIDE / 2, top + 10, Theme.ACCENT);
        g.text(this.font, Darkside.MODULES.get(selected).name(), left + SIDE + 8, top + 10, Theme.TEXT, false);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public void removed() {
        Darkside.MODULES.get(selected).save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
