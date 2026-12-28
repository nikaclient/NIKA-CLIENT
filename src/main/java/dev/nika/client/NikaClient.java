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
    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.nika.toggle_hud",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                hudEnabled = !hudEnabled;
            }
        });

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("nika", "hud"),
            (graphics, deltaTracker) -> renderHud(graphics)
        );
    }

    private static void renderHud(GuiGraphics graphics) {
        if (!hudEnabled) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        int x = 10;
        int y = 10;
        int purple = 0xFFB78CFF;
        int background = 0xAA190F29;
        int white = 0xFFFFFFFF;

        graphics.fill(x, y, x + 145, y + 60, background);
        graphics.fill(x, y, x + 145, y + 2, purple);
        graphics.drawString(minecraft.font, "NIKA CLIENT", x + 7, y + 7, purple);
        graphics.drawString(minecraft.font, "FPS: " + minecraft.getFps(), x + 7, y + 23, white);
        graphics.drawString(
            minecraft.font,
            "XYZ: " + (int) minecraft.player.getX() + " "
                + (int) minecraft.player.getY() + " "
                + (int) minecraft.player.getZ(),
            x + 7, y + 39, white
        );
    }
}
