package dev.darkflame.atmosphere;

import com.google.gson.Gson;
import dev.darkflame.Module;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Files;
import java.nio.file.Path;

/** Client-side time of day and weather. Only changes what this game draws. */
public final class Atmosphere implements Module {
    public static final String[] WEATHER_NAMES = {"Server", "Clear", "Rain", "Thunder"};

    public static final class Settings {
        /** Time of day in ticks (0 to 23999), or -1 to follow the server. */
        public int time = -1;
        /** Index into WEATHER_NAMES. */
        public int weather = 0;
    }

    public static Settings settings = new Settings();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("darkflame-atmosphere.json");
    }

    @Override
    public String name() {
        return "Time & Weather";
    }

    @Override
    public void init() {
        try {
            if (Files.exists(file())) {
                Settings s = new Gson().fromJson(Files.readString(file()), Settings.class);
                if (s != null) {
                    s.time = s.time < 0 ? -1 : s.time % 24000;
                    s.weather = Math.floorMod(s.weather, WEATHER_NAMES.length);
                    settings = s;
                }
            }
        } catch (Exception e) {
            System.err.println("[darkflame] Could not read time and weather settings: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), new Gson().toJson(settings));
        } catch (Exception e) {
            System.err.println("[darkflame] Could not save time and weather settings: " + e);
        }
    }

    @Override
    public Screen settingsScreen() {
        return new AtmosphereScreen();
    }
}
