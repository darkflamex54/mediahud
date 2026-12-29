package dev.darkflame.test;

import dev.darkflame.MenuScreen;
import dev.darkflame.atmosphere.Atmosphere;
import dev.darkflame.atmosphere.AtmosphereScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class ClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.waitTicks(100);
            Atmosphere.settings.time = 18000;
            Atmosphere.settings.weather = 3;
            context.waitTicks(40);
            context.runOnClient(client -> {
                long time = Math.floorMod(client.level.getOverworldClockTime(), 24000L);
                check(time == 18000, "time override, got " + time);
                check(client.level.getRainLevel(1) == 1 && client.level.getThunderLevel(1) == 1, "thunder override");
            });
            context.takeScreenshot("night-thunder");

            Atmosphere.settings.time = 6000;
            Atmosphere.settings.weather = 1;
            context.waitTicks(40);
            context.runOnClient(client -> check(client.level.getRainLevel(1) == 0, "clear override"));
            context.takeScreenshot("noon-clear");

            context.runOnClient(client -> client.gui.setScreen(new MenuScreen()));
            context.waitTicks(5);
            context.takeScreenshot("menu");
            context.runOnClient(client -> client.gui.setScreen(new AtmosphereScreen()));
            context.waitTicks(5);
            context.takeScreenshot("atmosphere");
            context.runOnClient(client -> client.gui.setScreen(
                    dev.darkflame.Darkflame.MODULES.get(0).settingsScreen()));
            context.waitTicks(5);
            context.takeScreenshot("media");
            context.runOnClient(client -> client.gui.setScreen(null));
            Atmosphere.settings.time = -1;
            Atmosphere.settings.weather = 0;
        }
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
