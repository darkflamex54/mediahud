package dev.darkflame;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The main menu: one button per module. */
public final class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Darkflame"));
    }

    @Override
    protected void init() {
        int y = this.height / 2 - 30;
        for (Module module : Darkflame.MODULES) {
            addRenderableWidget(Button.builder(Component.literal(module.name()),
                    b -> minecraft.gui.setScreen(module.settingsScreen()))
                    .bounds(this.width / 2 - 80, y, 160, 20).build());
            y += 24;
        }
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(this.width / 2 - 80, y + 10, 160, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "Darkflame", this.width / 2, this.height / 2 - 48, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
