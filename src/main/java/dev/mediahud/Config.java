package dev.mediahud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Settings, saved to config/mediahud.json. */
public final class Config {
    public static final int[] ACCENTS = {0xFFFA2D48, 0xFF1DB954, 0xFF3EA6FF, 0xFFB388FF, 0xFFFFB300, 0xFFFFFFFF};
    public static final String[] ACCENT_NAMES = {"Red", "Green", "Blue", "Purple", "Gold", "White"};
    public static final String[] LYRIC_MODES = {"Apple Music only", "All sources", "Off"};
    public static final String[] SOURCES = {"", "AppleMusic", "Spotify"};
    public static final String[] SOURCE_NAMES = {"Automatic", "Apple Music", "Spotify"};

    public boolean enabled = true;
    public boolean showArt = true;
    public boolean showProgress = true;
    public boolean showSource = true;
    public boolean textShadow = true;
    public boolean hideWhenPaused = false;
    public int accent = 0;
    public int lyricMode = 0;
    public int lyricLines = 3;
    public int lyricOffsetMs = 0;
    public int source = 0;
    public int width = 180;
    public int opacity = 60;
    public double scale = 1.0;
    /** Position as a fraction of the free screen space, so it survives window resizing. */
    public double x = 0.01;
    public double y = 0.02;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mediahud.json");
    }

    public static Config load() {
        try {
            if (Files.exists(file())) {
                Config c = GSON.fromJson(Files.readString(file()), Config.class);
                if (c != null) return c.clamp();
            }
        } catch (Exception e) {
            System.err.println("[mediahud] Could not read settings, using defaults: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[mediahud] Could not save settings: " + e);
        }
    }

    Config clamp() {
        accent = Math.floorMod(accent, ACCENTS.length);
        lyricMode = Math.floorMod(lyricMode, LYRIC_MODES.length);
        source = Math.floorMod(source, SOURCES.length);
        lyricLines = lyricLines <= 1 ? 1 : lyricLines >= 5 ? 5 : 3;
        width = Math.max(120, Math.min(300, width));
        opacity = Math.max(0, Math.min(100, opacity));
        scale = Math.max(0.5, Math.min(2.0, scale));
        x = Math.max(0, Math.min(1, x));
        y = Math.max(0, Math.min(1, y));
        return this;
    }
}
