package dev.darkside.atmosphere;

import com.google.gson.Gson;
import dev.darkside.Module;
import dev.darkside.ui.Page;
import net.fabricmc.loader.api.FabricLoader;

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
        return FabricLoader.getInstance().getConfigDir().resolve("darkside-atmosphere.json");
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
            System.err.println("[darkside] Could not read time and weather settings: " + e);
        }
    }

    @Override
    public void save() {
        try {
            Files.writeString(file(), new Gson().toJson(settings));
        } catch (Exception e) {
            System.err.println("[darkside] Could not save time and weather settings: " + e);
        }
    }

    @Override
    public void build(Page page) {
        String[] names = {"Server time", "Sunrise", "Day", "Noon", "Sunset", "Night", "Midnight"};
        int[] ticks = {-1, 23000, 1000, 6000, 12500, 14000, 18000};
        // Times down the left column, weather down the right.
        for (int i = 0; i < names.length; i++) {
            String time = names[i];
            int value = ticks[i];
            page.button(() -> time, () -> settings.time == value, () -> settings.time = value);
            if (i < WEATHER_NAMES.length) {
                int weather = i;
                String label = weather == 0 ? "Server weather" : WEATHER_NAMES[weather];
                page.button(() -> label, () -> settings.weather == weather, () -> settings.weather = weather);
            } else {
                page.newRow();
            }
        }
        page.slider("Custom time", 0, 23500, 500, () -> Math.max(0, settings.time),
                v -> settings.time = (int) v, v -> settings.time < 0 ? "server" : clock(settings.time));
    }

    /** Tick 0 is 6:00 in the morning; 1000 ticks are one hour. */
    private static String clock(int t) {
        return String.format("%02d:%02d", (t / 1000 + 6) % 24, (t % 1000) * 60 / 1000);
    }
}
