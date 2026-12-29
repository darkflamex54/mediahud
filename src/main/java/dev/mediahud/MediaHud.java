package dev.mediahud;

import com.mojang.blaze3d.platform.InputConstants;
import dev.mediahud.core.LyricsService;
import dev.mediahud.core.Track;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class MediaHud implements dev.darkside.Module {
    static Config config;
    static final MediaBridge bridge = new MediaBridge();
    static final LyricsService lyrics = new LyricsService();
    static final HudRenderer renderer = new HudRenderer();
    private static boolean settingsOpen;

    @Override
    public String name() {
        return "Media Player";
    }

    @Override
    public void build(dev.darkside.ui.Page page) {
        page.toggle("Show player", () -> config.enabled, v -> config.enabled = v);
        page.button(() -> "Move card", () -> net.minecraft.client.Minecraft.getInstance().gui.setScreen(new MoveScreen()));
        page.button(() -> "Source: " + Config.SOURCE_NAMES[config.source], () -> {
            config.source = (config.source + 1) % Config.SOURCES.length;
            bridge.send("pref " + Config.SOURCES[config.source]);
        });
        page.button(() -> "Lyrics: " + new String[]{"Apple Music", "All", "Off"}[config.lyricMode],
                () -> config.lyricMode = (config.lyricMode + 1) % Config.LYRIC_MODES.length);
        page.slider("Size", 0.5, 2.0, 0.05, () -> config.scale, v -> config.scale = v, v -> Math.round(v * 100) + "%");
        page.slider("Width", 120, 300, 10, () -> config.width, v -> config.width = (int) v, v -> "" + (int) v);
        page.slider("Background", 0, 100, 5, () -> config.opacity, v -> config.opacity = (int) v, v -> (int) v + "%");
        page.button(() -> "Color: " + Config.ACCENT_NAMES[config.accent],
                () -> config.accent = (config.accent + 1) % Config.ACCENTS.length);
        page.slider("Lyric lines", 1, 5, 2, () -> config.lyricLines, v -> config.lyricLines = (int) v, v -> "" + (int) v);
        page.slider("Lyric timing", -5000, 5000, 250, () -> config.lyricOffsetMs,
                v -> config.lyricOffsetMs = (int) v, v -> (v > 0 ? "+" : "") + (int) v + " ms");
        page.toggle("Album art", () -> config.showArt, v -> config.showArt = v);
        page.toggle("Progress bar", () -> config.showProgress, v -> config.showProgress = v);
        page.toggle("Source name", () -> config.showSource, v -> config.showSource = v);
        page.toggle("Hide paused", () -> config.hideWhenPaused, v -> config.hideWhenPaused = v);
        page.buttonRow(new String[]{"Previous", "Play / Pause", "Next"},
                new Runnable[]{() -> bridge.send("prev"), () -> bridge.send("toggle"), () -> bridge.send("next")});
    }

    @Override
    public void save() {
        config.save();
    }

    @Override
    public void init() {
        config = Config.load();
        bridge.start(Config.SOURCES[config.source]);

        KeyMapping.Category category = dev.darkside.Darkside.category;
        int unbound = InputConstants.UNKNOWN.getValue();
        KeyMapping toggle = key("toggle", unbound, category);
        KeyMapping next = key("next", unbound, category);
        KeyMapping previous = key("previous", unbound, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) bridge.send("toggle");
            while (next.consumeClick()) bridge.send("next");
            while (previous.consumeClick()) bridge.send("prev");
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("card"), (graphics, delta) -> drawHud(graphics));
    }

    private static void drawHud(GuiGraphicsExtractor graphics) {
        // The move screen draws its own preview.
        if (!config.enabled || net.minecraft.client.Minecraft.getInstance().gui.screen() instanceof MoveScreen) return;
        Track t = bridge.track();
        if (t == null || (config.hideWhenPaused && !t.playing())) return;
        renderer.draw(graphics, config, t, bridge.art(), lyrics);
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.mediahud." + name, InputConstants.Type.KEYSYM, code, category));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("mediahud", path);
    }
}
