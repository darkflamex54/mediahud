# Darkside (Fabric, Minecraft 26.2)

Press **M** in game for the menu.

- **Player Size**: draws your own player bigger or smaller. Hitbox and camera stay the same.
- **Media Player** (Windows only): shows what is playing, with synced lyrics from lrclib.net.
- **Time & Weather**: changes what your game shows. The server is not affected.

## Install
Download `darkside-jar` from the latest green run in the Actions tab. Put the jar and Fabric API for 26.2 in `%appdata%\.minecraft\mods`, and remove the old mediahud jar.

## Adding a feature
Implement `dev.darkside.Module` and add it to the list in `Darkside.MODULES`.
