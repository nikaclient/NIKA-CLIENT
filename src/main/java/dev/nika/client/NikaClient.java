package dev.nika.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class NikaClient implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static KeyMapping openMenuKey;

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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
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

    public static boolean isHudEnabled() {
        return hudEnabled;
    }

    public static void toggleHud() {
        hudEnabled = !hudEnabled;
    }

    private static void renderHud(GuiGraphics graphics) {
        if (!hudEnabled) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        int x = 10;
        int y = 10;
        int purple = 0xFFD0A8FF;
        int background = 0xCC160F22;
        int white = 0xFFFFFFFF;

        graphics.fill(x, y, x + 156, y + 62, background);
        graphics.fill(x, y, x + 156, y + 2, purple);
        graphics.drawString(minecraft.font, "VOID CLIENT", x + 8, y + 8, purple);
        graphics.drawString(minecraft.font, "FPS: " + minecraft.getFps(), x + 8, y + 25, white);
        graphics.drawString(
            minecraft.font,
            "XYZ: " + (int) minecraft.player.getX() + " "
                + (int) minecraft.player.getY() + " "
                + (int) minecraft.player.getZ(),
            x + 8, y + 42, white
        );
    }
}
