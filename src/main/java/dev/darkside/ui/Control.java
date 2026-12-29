package dev.darkside.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** Base for the menu's own widgets. */
abstract class Control extends AbstractWidget {
    Control(int x, int y, int w, int h, String label) {
        super(x, y, w, h, Component.literal(label));
    }

    final Font font() {
        return Minecraft.getInstance().font;
    }

    final void background(GuiGraphicsExtractor g) {
        Theme.box(g, getX(), getY(), getWidth(), getHeight(), isHovered() ? Theme.HOVER : Theme.CONTROL);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
