package dev.darkflame.atmosphere;

import dev.darkflame.MenuScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AtmosphereScreen extends Screen {
    private static final String[] TIMES = {"Server", "Sunrise", "Day", "Noon", "Sunset", "Night", "Midnight"};
    private static final int[] TICKS = {-1, 23000, 1000, 6000, 12500, 14000, 18000};

    public AtmosphereScreen() {
        super(Component.literal("Time & Weather"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 154, right = this.width / 2 + 4;
        for (int i = 0; i < TIMES.length; i++) {
            int ticks = TICKS[i];
            button("Time: " + TIMES[i], ticks == Atmosphere.settings.time, left, 36 + i * 22,
                    () -> Atmosphere.settings.time = ticks);
        }
        for (int i = 0; i < Atmosphere.WEATHER_NAMES.length; i++) {
            int weather = i;
            button("Weather: " + Atmosphere.WEATHER_NAMES[i], weather == Atmosphere.settings.weather, right, 36 + i * 22,
                    () -> Atmosphere.settings.weather = weather);
        }
        button("Earlier", false, right, 36 + 5 * 22, () -> shift(-500));
        button("Later", false, right, 36 + 6 * 22, () -> shift(500));
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(this.width / 2 - 75, this.height - 26, 150, 20).build());
    }

    private static void shift(int by) {
        int from = Atmosphere.settings.time < 0 ? 6000 : Atmosphere.settings.time;
        Atmosphere.settings.time = Math.floorMod(from + by, 24000);
    }

    private void button(String label, boolean selected, int x, int y, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(selected ? "> " + label + " <" : label), b -> {
            action.run();
            rebuildWidgets();
        }).bounds(x, y, 150, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int t = Atmosphere.settings.time;
        // Tick 0 is 6:00 in the morning; 1000 ticks are one hour.
        String clock = t < 0 ? "following the server"
                : String.format("%02d:%02d", (t / 1000 + 6) % 24, (t % 1000) * 60 / 1000);
        graphics.centeredText(this.font, "Time & Weather (" + clock + ")", this.width / 2, 14, 0xFFFFFFFF);
    }

    @Override
    public void removed() {
        Atmosphere.save();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(new MenuScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
