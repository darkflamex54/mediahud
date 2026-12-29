package dev.mediahud;

import dev.mediahud.core.Track;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** Settings buttons, with a live preview that can be dragged anywhere. */
public final class SettingsScreen extends Screen {
    private Config c;
    private boolean dragging, moving;
    private double grabX, grabY;
    private int index;

    public SettingsScreen() {
        super(Component.literal("Media HUD"));
    }

    @Override
    protected void init() {
        c = MediaHud.config;
        index = 0;
        if (moving) {
            addRenderableWidget(Button.builder(Component.literal("Back to settings"), b -> {
                moving = false;
                rebuildWidgets();
            }).bounds(this.width / 2 - 75, this.height - 26, 150, 20).build());
            return;
        }
        option(() -> "HUD: " + onOff(c.enabled), () -> c.enabled = !c.enabled);
        option(() -> "Source: " + Config.SOURCE_NAMES[c.source], () -> {
            c.source = (c.source + 1) % Config.SOURCES.length;
            MediaHud.bridge.send("pref " + Config.SOURCES[c.source]);
        });
        option(() -> "Lyrics: " + Config.LYRIC_MODES[c.lyricMode],
                () -> c.lyricMode = (c.lyricMode + 1) % Config.LYRIC_MODES.length);
        option(() -> "Lyric lines: " + c.lyricLines, () -> c.lyricLines = c.lyricLines >= 5 ? 1 : c.lyricLines + 2);
        option(() -> "Lyrics earlier (" + c.lyricOffsetMs + " ms)", () -> c.lyricOffsetMs = Math.min(5000, c.lyricOffsetMs + 250));
        option(() -> "Lyrics later", () -> c.lyricOffsetMs = Math.max(-5000, c.lyricOffsetMs - 250));
        option(() -> "Accent: " + Config.ACCENT_NAMES[c.accent], () -> c.accent = (c.accent + 1) % Config.ACCENTS.length);
        option(() -> "Size: " + Math.round(c.scale * 100) + "%", () -> c.scale = c.scale >= 2.0 ? 0.5 : c.scale + 0.25);
        option(() -> "Width: " + c.width, () -> c.width = c.width >= 300 ? 120 : c.width + 30);
        option(() -> "Background: " + c.opacity + "%", () -> c.opacity = c.opacity >= 100 ? 0 : c.opacity + 20);
        option(() -> "Album art: " + onOff(c.showArt), () -> c.showArt = !c.showArt);
        option(() -> "Progress bar: " + onOff(c.showProgress), () -> c.showProgress = !c.showProgress);
        option(() -> "Source name: " + onOff(c.showSource), () -> c.showSource = !c.showSource);
        option(() -> "Text shadow: " + onOff(c.textShadow), () -> c.textShadow = !c.textShadow);
        option(() -> "Hide when paused: " + onOff(c.hideWhenPaused), () -> c.hideWhenPaused = !c.hideWhenPaused);
        option(() -> "Reset everything", () -> {
            MediaHud.config = new Config();
            MediaHud.bridge.send("pref ");
            c = MediaHud.config;
            rebuildWidgets();
        });

        int y = this.height - 26;
        String[] labels = {"Previous", "Play/Pause", "Next", "Move card", "Done"};
        String[] commands = {"prev", "toggle", "next", "move", null};
        for (int i = 0; i < 5; i++) {
            String command = commands[i];
            addRenderableWidget(Button.builder(Component.literal(labels[i]), b -> {
                if (command == null) onClose();
                else if (command.equals("move")) {
                    moving = true;
                    rebuildWidgets();
                } else MediaHud.bridge.send(command);
            }).bounds(this.width / 2 - 158 + i * 64, y, 60, 20).build());
        }
    }

    /** Two columns of eight buttons, centred. */
    private void option(Supplier<String> label, Runnable change) {
        int column = index / 8, row = index % 8;
        index++;
        int rowHeight = Math.min(22, Math.max(14, (this.height - 56) / 8));
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            change.run();
            b.setMessage(Component.literal(label.get()));
            if (label.get().startsWith("Lyrics ") || label.get().startsWith("Reset")) rebuildWidgets();
        }).bounds(this.width / 2 - 157 + column * 159, 24 + row * rowHeight, 155, rowHeight - 2).build());
    }

    private static String onOff(boolean value) {
        return value ? "On" : "Off";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        // The card goes first so the buttons stay readable on top of it.
        Track t = MediaHud.bridge.track();
        if (t == null) {
            t = new Track(true, "Preview", "Nothing playing yet", "Start some music", "", 42_000, 180_000,
                    System.currentTimeMillis());
            MediaHud.renderer.draw(graphics, MediaHud.config, t, null, null);
        } else {
            MediaHud.renderer.draw(graphics, MediaHud.config, t, MediaHud.bridge.art(), MediaHud.lyrics);
        }
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        String heading = moving ? "Drag the card where you want it" : "Media HUD settings";
        graphics.centeredText(this.font, heading, this.width / 2, 9, 0xFFFFFFFF);
        String problem = MediaHud.bridge.problem();
        if (problem != null) graphics.centeredText(this.font, problem, this.width / 2, this.height - 38, 0xFFFF6666);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        HudRenderer r = MediaHud.renderer;
        if (moving && event.x() >= r.left && event.x() < r.left + r.width && event.y() >= r.top && event.y() < r.top + r.height) {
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
        int freeX = Math.max(1, this.width - MediaHud.renderer.width);
        int freeY = Math.max(1, this.height - MediaHud.renderer.height);
        MediaHud.config.x = Math.max(0, Math.min(1, (event.x() - grabX) / freeX));
        MediaHud.config.y = Math.max(0, Math.min(1, (event.y() - grabY) / freeY));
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
        minecraft.gui.setScreen(new dev.darkflame.MenuScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
