package dev.mediahud;

import com.mojang.blaze3d.platform.InputConstants;
import dev.mediahud.core.LyricsService;
import dev.mediahud.core.Track;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class MediaHud implements ClientModInitializer {
    static Config config;
    static final MediaBridge bridge = new MediaBridge();
    static final LyricsService lyrics = new LyricsService();
    static final HudRenderer renderer = new HudRenderer();
    private static boolean settingsOpen;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        bridge.start(Config.SOURCES[config.source]);

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        KeyMapping settings = key("settings", InputConstants.KEY_M, category);
        int unbound = InputConstants.UNKNOWN.getValue();
        KeyMapping toggle = key("toggle", unbound, category);
        KeyMapping next = key("next", unbound, category);
        KeyMapping previous = key("previous", unbound, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (settings.consumeClick()) client.gui.setScreen(new SettingsScreen());
            while (toggle.consumeClick()) bridge.send("toggle");
            while (next.consumeClick()) bridge.send("next");
            while (previous.consumeClick()) bridge.send("prev");
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("card"), (graphics, delta) -> drawHud(graphics));
    }

    private static void drawHud(GuiGraphicsExtractor graphics) {
        // The settings screen draws its own preview.
        if (!config.enabled || net.minecraft.client.Minecraft.getInstance().gui.screen() instanceof SettingsScreen) return;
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
