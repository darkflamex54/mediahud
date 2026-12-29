package dev.darkside;

import net.minecraft.client.gui.screens.Screen;

/** A feature of the mod. To add one, implement this and list it in Darkside.MODULES. */
public interface Module {
    String name();

    default void init() {}

    Screen settingsScreen();
}
