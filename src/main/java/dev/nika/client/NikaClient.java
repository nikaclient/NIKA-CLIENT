package dev.nika.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class NikaClient implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static boolean fpsEnabled = true;
    private static boolean coordinatesEnabled = true;
    private static boolean directionEnabled = true;
    private static boolean clockEnabled = true;
    private static boolean minimapEnabled = true;
    private static boolean customFovEnabled = true;
    private static KeyMapping openMenuKey;
    private static KeyMapping fovIncreaseKey;
    private static KeyMapping fovDecreaseKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.voidclient.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
            )
        );

        fovIncreaseKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.voidclient.fov_increase", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, KeyMapping.Category.MISC));
        fovDecreaseKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.voidclient.fov_decrease", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_BRACKET, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (customFovEnabled && fovIncreaseKey.consumeClick()) {
                int current = client.options.fov().get();
                client.options.fov().set(Math.min(110, current + 5));
            }
            while (customFovEnabled && fovDecreaseKey.consumeClick()) {
                int current = client.options.fov().get();
                client.options.fov().set(Math.max(30, current - 5));
            }
            while (openMenuKey.consumeClick()) {
                if (client.screen instanceof VoidMenuScreen) {
                    client.setScreen(null);
                } else if (client.screen == null) {
                    client.setScreen(new VoidMenuScreen());
                }
            }
        });

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("voidclient", "hud"),
            (graphics, deltaTracker) -> renderHud(graphics)
        );
    }

    public static boolean isHudEnabled() { return hudEnabled; }
    public static void toggleHud() { hudEnabled = !hudEnabled; }
    public static boolean isFpsEnabled() { return fpsEnabled; }
    public static void toggleFps() { fpsEnabled = !fpsEnabled; }
    public static boolean isCoordinatesEnabled() { return coordinatesEnabled; }
    public static void toggleCoordinates() { coordinatesEnabled = !coordinatesEnabled; }
    public static boolean isDirectionEnabled() { return directionEnabled; }
    public static void toggleDirection() { directionEnabled = !directionEnabled; }
    public static boolean isClockEnabled() { return clockEnabled; }
    public static void toggleClock() { clockEnabled = !clockEnabled; }
    public static boolean isMinimapEnabled() { return minimapEnabled; }
    public static void toggleMinimap() { minimapEnabled = !minimapEnabled; }
    public static boolean isCustomFovEnabled() { return customFovEnabled; }
    public static void toggleCustomFov() { customFovEnabled = !customFovEnabled; }

    private static void renderHud(GuiGraphics graphics) {
        if (!hudEnabled) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        int x = 10;
        int y = 10;
        int purple = 0xFFD0A8FF;
        int background = 0xCC160F22;
        int white = 0xFFFFFFFF;
        int line = 0;

        graphics.fill(x, y, x + 174, y + 22 + enabledLineCount() * 17, background);
        graphics.fill(x, y, x + 174, y + 2, purple);
        graphics.drawString(minecraft.font, "VOID CLIENT", x + 8, y + 8, purple);
        y += 24;

        if (fpsEnabled) {
            graphics.drawString(minecraft.font, "FPS: " + minecraft.getFps(), x + 8, y + line++ * 17, white);
        }
        if (coordinatesEnabled) {
            graphics.drawString(minecraft.font,
                "XYZ: " + (int) minecraft.player.getX() + " "
                    + (int) minecraft.player.getY() + " " + (int) minecraft.player.getZ(),
                x + 8, y + line++ * 17, white);
        }
        if (directionEnabled) {
            Direction facing = minecraft.player.getDirection();
            graphics.drawString(minecraft.font, "Facing: " + facing.getName().toUpperCase(),
                x + 8, y + line++ * 17, white);
        }
        if (clockEnabled) {
            graphics.drawString(minecraft.font,
                "Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                x + 8, y + line++ * 17, white);
        }
        if (minimapEnabled) {
            float yaw = minecraft.player.getYRot();
            String[] compass = {"S", "W", "N", "E"};
            int sector = Math.floorMod(Math.round(yaw / 90f), 4);
            String compassText = compass[sector] + "  |  " + compass[(sector + 1) % 4] + "  |  " + compass[(sector + 2) % 4];
            graphics.drawString(minecraft.font, "Compass: " + compassText, x + 8, y + line * 17, purple);
        }
    }

    private static int enabledLineCount() {
        int count = 0;
        if (fpsEnabled) count++;
        if (coordinatesEnabled) count++;
        if (directionEnabled) count++;
        if (clockEnabled) count++;
        if (minimapEnabled) count++;
        return count;
    }
}
