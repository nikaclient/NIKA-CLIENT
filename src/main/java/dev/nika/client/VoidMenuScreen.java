package dev.nika.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VoidMenuScreen extends Screen {
    public VoidMenuScreen() {
        super(Component.literal("VOID CLIENT"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 34;

        this.addRenderableWidget(
            Button.builder(
                Component.literal("HUD: " + (NikaClient.isHudEnabled() ? "ON" : "OFF")),
                button -> {
                    NikaClient.toggleHud();
                    button.setMessage(Component.literal(
                        "HUD: " + (NikaClient.isHudEnabled() ? "ON" : "OFF")
                    ));
                }
            ).bounds(centerX - 100, top, 200, 20).build()
        );

        this.addRenderableWidget(
            Button.builder(
                Component.literal("Close"),
                button -> this.onClose()
            ).bounds(centerX - 100, top + 28, 200, 20).build()
        );
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        int centerX = this.width / 2;
        graphics.drawCenteredString(this.font, "VOID CLIENT", centerX, this.height / 2 - 76, 0xFFD0A8FF);
        graphics.drawCenteredString(this.font, "Fabric 1.21.11  |  Private world tools", centerX, this.height / 2 - 58, 0xFFB9A6CC);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
