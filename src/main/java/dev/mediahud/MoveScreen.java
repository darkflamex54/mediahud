package dev.mediahud;

import dev.darkside.ui.MenuScreen;
import dev.mediahud.core.Track;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag the media card anywhere. Esc goes back to the menu. */
public final class MoveScreen extends Screen {
    private boolean dragging;
    private double grabX, grabY;

    public MoveScreen() {
        super(Component.literal("Move media player"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "Drag the card. Press Esc when done.", this.width / 2, this.height / 2, 0xFFFFFFFF);
        Track t = MediaHud.bridge.track();
        if (t == null) {
            t = new Track(true, "Preview", "Nothing playing yet", "Start some music", "", 42_000, 180_000,
                    System.currentTimeMillis());
            MediaHud.renderer.draw(graphics, MediaHud.config, t, null, null);
        } else {
            MediaHud.renderer.draw(graphics, MediaHud.config, t, MediaHud.bridge.art(), MediaHud.lyrics);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        HudRenderer r = MediaHud.renderer;
        if (event.x() >= r.left && event.x() < r.left + r.width && event.y() >= r.top && event.y() < r.top + r.height) {
            dragging = true;
            grabX = event.x() - r.left;
            grabY = event.y() - r.top;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.mouseDragged(event, dx, dy);
        MediaHud.config.x = Math.max(0, Math.min(1, (event.x() - grabX) / Math.max(1, this.width - MediaHud.renderer.width)));
        MediaHud.config.y = Math.max(0, Math.min(1, (event.y() - grabY) / Math.max(1, this.height - MediaHud.renderer.height)));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        MediaHud.config.save();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(new MenuScreen(0));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
