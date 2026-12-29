package dev.darkside.test;

import dev.darkside.ui.MenuScreen;
import dev.darkside.size.PlayerSize;
import net.minecraft.client.CameraType;
import dev.darkside.atmosphere.Atmosphere;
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

            context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            context.waitTicks(20);
            context.takeScreenshot("size-normal");
            PlayerSize.settings.enabled = true;
            PlayerSize.settings.size = 2.5;
            context.waitTicks(10);
            context.takeScreenshot("size-giant");
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));

            String[] pages = {"media", "weather", "size"};
            for (int i = 0; i < pages.length; i++) {
                int page = i;
                context.runOnClient(client -> client.gui.setScreen(new MenuScreen(page)));
                context.waitTicks(5);
                context.takeScreenshot("menu-" + pages[i]);
            }
            // A real mouse click on the "Enabled" switch of the size page.
            double[] at = context.computeOnClient(client -> {
                double s = client.getWindow().getGuiScale();
                int w = client.getWindow().getGuiScaledWidth(), h = client.getWindow().getGuiScaledHeight();
                return new double[]{((w - 370) / 2 + 130) * s, ((h - 228) / 2 + 40) * s};
            });
            context.getInput().setCursorPos(at[0], at[1]);
            context.getInput().pressMouse(0);
            context.waitTicks(5);
            check(!PlayerSize.settings.enabled, "clicking the switch turns size off");
            context.runOnClient(client -> client.gui.setScreen(null));
            Atmosphere.settings.time = -1;
            Atmosphere.settings.weather = 0;
        }
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
