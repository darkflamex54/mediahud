package dev.darkflame;

import net.minecraft.client.gui.screens.Screen;

/** A feature of the mod. To add one, implement this and list it in Darkflame.MODULES. */
public interface Module {
    String name();

    default void init() {}

    Screen settingsScreen();
}
