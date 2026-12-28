# VOID CLIENT

A lightweight client-side Fabric utility mod for Minecraft Java 1.21.11.

## Features
- Compact HUD: FPS, coordinates, facing direction, and local clock.
- Compass and terrain minimap with saved waypoint markers.
- Press **M** to save a waypoint; up to 20 positions are stored in the client config.
- Press **Right Shift** to open the VOID menu.
- Press **[** and **]** to adjust custom FOV when enabled.
- Nearby storage coordinate list (chests, barrels, ender chests, and shulker boxes).
- Nearby respawn-anchor warning, optional crouch, and Glowstone hotbar selection.
- Totem reminder and basic clutch hint.
- FPS and render-distance presets.
- Installed Fabric mods list and persistent configuration.

## Notes
This is a client-side helper mod, not a standalone Minecraft client. Minecraft, Fabric Loader, and Fabric API are required separately. Anchor detection is a proximity warning/helper; it does not place blocks or automate attacks. Resource packs can still be managed through Minecraft's built-in Resource Packs screen.

## Build
Use Java 21 and run:

```sh
gradle build
```

The mod JAR is created under `build/libs/`.
