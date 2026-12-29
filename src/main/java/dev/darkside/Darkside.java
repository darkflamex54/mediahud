package dev.darkside;

import com.mojang.blaze3d.platform.InputConstants;
import dev.darkside.atmosphere.Atmosphere;
import dev.darkside.size.PlayerSize;
import dev.darkside.ui.MenuScreen;
import dev.mediahud.MediaHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import java.util.List;

public final class Darkside implements ClientModInitializer {
    public static final List<Module> MODULES = List.of(new MediaHud(), new Atmosphere(), new PlayerSize());
    public static KeyMapping.Category category;

    @Override
    public void onInitializeClient() {
        category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("darkside", "main"));
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.darkside.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_M, category));
        MODULES.forEach(Module::init);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) client.gui.setScreen(new MenuScreen());
        });
    }
}
