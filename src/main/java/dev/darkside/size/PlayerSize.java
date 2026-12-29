package dev.darkside.size;

import com.google.gson.Gson;
import dev.darkside.Module;
import dev.darkside.ui.Page;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Draws your own player bigger or smaller. Hitbox and camera do not change. */
public final class PlayerSize implements Module {
    public static final class Settings {
        public boolean enabled = false;
        public double size = 1.0;
    }

    public static Settings settings = new Settings();

    /** What to multiply the model by. */
    public static float factor() {
        return settings.enabled ? (float) settings.size : 1f;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("darkside-size.json");
    }

    @Override
    public String name() {
        return "Player Size";
    }

    @Override
    public void init() {
        try {
            if (Files.exists(file())) {
                Settings s = new Gson().fromJson(Files.readString(file()), Settings.class);
                if (s != null) {
                    s.size = Math.max(0.25, Math.min(3.0, s.size));
                    settings = s;
                }
            }
        } catch (Exception e) {
            System.err.println("[darkside] Could not read size settings: " + e);
        }
    }

    @Override
    public void save() {
        try {
            Files.writeString(file(), new Gson().toJson(settings));
        } catch (Exception e) {
            System.err.println("[darkside] Could not save size settings: " + e);
        }
    }

    @Override
    public void build(Page page) {
        page.toggle("Enabled", () -> settings.enabled, v -> settings.enabled = v);
        page.slider("Size", 0.25, 3.0, 0.05, () -> settings.size, v -> settings.size = v,
                v -> Math.round(v * 100) + "%");
        page.button(() -> "Small (50%)", () -> preset(0.5));
        page.button(() -> "Normal (100%)", () -> preset(1.0));
        page.button(() -> "Big (150%)", () -> preset(1.5));
        page.button(() -> "Giant (250%)", () -> preset(2.5));
    }

    private static void preset(double size) {
        settings.size = size;
        settings.enabled = true;
    }
}
