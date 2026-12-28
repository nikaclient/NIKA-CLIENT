package dev.nika.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VoidMenuScreen extends Screen {
    public VoidMenuScreen() { super(Component.literal("VOID CLIENT")); }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = Math.max(28, this.height / 2 - 100);
        int width = 220, height = 20, gap = 22;
        addToggle(centerX, top, width, height, "HUD", NikaClient.isHudEnabled(), NikaClient::toggleHud);
        addToggle(centerX, top + gap, width, height, "FPS Counter", NikaClient.isFpsEnabled(), NikaClient::toggleFps);
        addToggle(centerX, top + gap * 2, width, height, "Coordinates", NikaClient.isCoordinatesEnabled(), NikaClient::toggleCoordinates);
        addToggle(centerX, top + gap * 3, width, height, "Direction", NikaClient.isDirectionEnabled(), NikaClient::toggleDirection);
        addToggle(centerX, top + gap * 4, width, height, "Clock", NikaClient.isClockEnabled(), NikaClient::toggleClock);
        addToggle(centerX, top + gap * 5, width, height, "Compass", NikaClient.isMinimapEnabled(), NikaClient::toggleMinimap);
        addToggle(centerX, top + gap * 6, width, height, "Custom FOV", NikaClient.isCustomFovEnabled(), NikaClient::toggleCustomFov);
        addToggle(centerX, top + gap * 7, width, height, "Storage ESP", NikaClient.isStorageEspEnabled(), NikaClient::toggleStorageEsp);
        this.addRenderableWidget(Button.builder(Component.literal("Close"), button -> this.onClose())
            .bounds(centerX - width / 2, top + gap * 8, width, height).build());
    }

    private void addToggle(int centerX, int y, int width, int height, String label, boolean enabled, Runnable toggle) {
        Button button = Button.builder(Component.literal(label + ": " + (enabled ? "ON" : "OFF")), b -> {
            toggle.run();
            b.setMessage(Component.literal(label + ": " + (isEnabled(label) ? "ON" : "OFF")));
        }).bounds(centerX - width / 2, y, width, height).build();
        this.addRenderableWidget(button);
    }

    private boolean isEnabled(String label) {
        return switch (label) {
            case "HUD" -> NikaClient.isHudEnabled();
            case "FPS Counter" -> NikaClient.isFpsEnabled();
            case "Coordinates" -> NikaClient.isCoordinatesEnabled();
            case "Direction" -> NikaClient.isDirectionEnabled();
            case "Clock" -> NikaClient.isClockEnabled();
            case "Compass" -> NikaClient.isMinimapEnabled();
            case "Custom FOV" -> NikaClient.isCustomFovEnabled();
            case "Storage ESP" -> NikaClient.isStorageEspEnabled();
            default -> false;
        };
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        int centerX = this.width / 2;
        graphics.drawCenteredString(this.font, "VOID CLIENT", centerX, Math.max(10, this.height / 2 - 130), 0xFFD0A8FF);
        graphics.drawCenteredString(this.font, "Fabric 1.21.11 | Client modules", centerX, Math.max(24, this.height / 2 - 114), 0xFFB9A6CC);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}