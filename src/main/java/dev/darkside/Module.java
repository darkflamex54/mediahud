package dev.darkside;

import dev.darkside.ui.Page;

/** A feature of the mod. To add one, implement this and list it in Darkside.MODULES. */
public interface Module {
    String name();

    default void init() {}

    /** Add this module's controls to the menu. */
    void build(Page page);

    /** Called when the menu closes or switches away. */
    default void save() {}
}
