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
        int top = Math.max(34, this.height / 2 - 82);
        int width = 210;
        int height = 20;
        int gap = 24;

        addToggle(centerX, top, width, height, "HUD", NikaClient.isHudEnabled(), NikaClient::toggleHud);
        addToggle(centerX, top + gap, width, height, "FPS", NikaClient.isFpsEnabled(), NikaClient::toggleFps);
        addToggle(centerX, top + gap * 2, width, height, "Coordinates", NikaClient.isCoordinatesEnabled(), NikaClient::toggleCoordinates);
        addToggle(centerX, top + gap * 3, width, height, "Direction", NikaClient.isDirectionEnabled(), NikaClient::toggleDirection);
        addToggle(centerX, top + gap * 4, width, height, "Clock", NikaClient.isClockEnabled(), NikaClient::toggleClock);
        addToggle(centerX, top + gap * 5, width, height, "Compass Minimap", NikaClient.isMinimapEnabled(), NikaClient::toggleMinimap);
        addToggle(centerX, top + gap * 6, width, height, "Custom FOV", NikaClient.isCustomFovEnabled(), NikaClient::toggleCustomFov);

        this.addRenderableWidget(
            Button.builder(Component.literal("Close"), button -> this.onClose())
                .bounds(centerX - width / 2, top + gap * 7, width, height).build()
        );
    }

    private void addToggle(int centerX, int y, int width, int height,
                           String label, boolean enabled, Runnable toggle) {
        Button button = Button.builder(
            Component.literal(label + ": " + (enabled ? "ON" : "OFF")),
            b -> {
                toggle.run();
                b.setMessage(Component.literal(label + ": " +
                    (isEnabled(label) ? "ON" : "OFF")));
            }
        ).bounds(centerX - width / 2, y, width, height).build();
        this.addRenderableWidget(button);
    }

    private boolean isEnabled(String label) {
        return switch (label) {
            case "HUD" -> NikaClient.isHudEnabled();
            case "FPS" -> NikaClient.isFpsEnabled();
            case "Coordinates" -> NikaClient.isCoordinatesEnabled();
            case "Direction" -> NikaClient.isDirectionEnabled();
            case "Clock" -> NikaClient.isClockEnabled();
            case "Compass Minimap" -> NikaClient.isMinimapEnabled();
            case "Custom FOV" -> NikaClient.isCustomFovEnabled();
            default -> false;
        };
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        int centerX = this.width / 2;
        graphics.drawCenteredString(this.font, "VOID CLIENT", centerX, Math.max(12, this.height / 2 - 112), 0xFFD0A8FF);
        graphics.drawCenteredString(this.font, "Fabric 1.21.11 | Client modules", centerX, Math.max(26, this.height / 2 - 96), 0xFFB9A6CC);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
