package dev.nika.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.awt.Desktop;
import net.fabricmc.loader.api.FabricLoader;

public final class VoidMenuScreen extends Screen {
    public VoidMenuScreen() { super(Component.literal("VOID CLIENT")); }

    @Override
    protected void init() {
        int cx = this.width / 2, top = Math.max(10, this.height / 2 - 160);
        int w = 220, h = 20, gap = 20;
        addToggle(cx, top, w, h, "HUD", NikaClient.isHudEnabled(), NikaClient::toggleHud);
        addToggle(cx, top + gap, w, h, "FPS Counter", NikaClient.isFpsEnabled(), NikaClient::toggleFps);
        addToggle(cx, top + gap * 2, w, h, "Coordinates", NikaClient.isCoordinatesEnabled(), NikaClient::toggleCoordinates);
        addToggle(cx, top + gap * 3, w, h, "Direction", NikaClient.isDirectionEnabled(), NikaClient::toggleDirection);
        addToggle(cx, top + gap * 4, w, h, "Clock", NikaClient.isClockEnabled(), NikaClient::toggleClock);
        addToggle(cx, top + gap * 5, w, h, "Compass", NikaClient.isMinimapEnabled(), NikaClient::toggleMinimap);
        addToggle(cx, top + gap * 6, w, h, "Custom FOV", NikaClient.isCustomFovEnabled(), NikaClient::toggleCustomFov);
        addToggle(cx, top + gap * 7, w, h, "Storage ESP", NikaClient.isStorageEspEnabled(), NikaClient::toggleStorageEsp);
        addToggle(cx, top + gap * 8, w, h, "FPS Boost", NikaClient.isFpsBoostEnabled(), NikaClient::toggleFpsBoost);
        addToggle(cx, top + gap * 9, w, h, "No Lag Preset", NikaClient.isNoLagEnabled(), NikaClient::toggleNoLag);
        addToggle(cx, top + gap * 10, w, h, "Auto Totem", NikaClient.isAutoTotemEnabled(), NikaClient::toggleAutoTotem);
        this.addRenderableWidget(Button.builder(Component.literal("Save Config"), b -> {
            NikaClient.saveConfig();
            b.setMessage(Component.literal("Config Saved"));
        }).bounds(cx - w / 2, top + gap * 15, w, h).build());
        this.addRenderableWidget(Button.builder(Component.literal("Installed Mods"), b ->
            this.minecraft.setScreen(new InstalledModsScreen(this)))
            .bounds(cx - w / 2, top + gap * 11, w, h).build());
        this.addRenderableWidget(Button.builder(Component.literal("Add Waypoint (M)"), b ->
            NikaClient.addWaypoint(this.minecraft))
            .bounds(cx - w / 2, top + gap * 12, w, h).build());
        this.addRenderableWidget(Button.builder(Component.literal("Open Resource Packs Folder"), b -> {
            try {
                var folder = FabricLoader.getInstance().getGameDir().resolve("resourcepacks");
                try { java.nio.file.Files.createDirectories(folder); } catch (Exception ignored) { }
                Desktop.getDesktop().open(folder.toFile());
            } catch (Exception ignored) { }
        }).bounds(cx - w / 2, top + gap * 13, w, h).build());
        this.addRenderableWidget(Button.builder(Component.literal("Close"), b -> this.onClose())
            .bounds(cx - w / 2, top + gap * 14, w, h).build());
    }

    private void addToggle(int cx, int y, int w, int h, String label, boolean enabled, Runnable toggle) {
        this.addRenderableWidget(Button.builder(Component.literal(label + ": " + (enabled ? "ON" : "OFF")), b -> {
            toggle.run();
            b.setMessage(Component.literal(label + ": " + (isEnabled(label) ? "ON" : "OFF")));
        }).bounds(cx - w / 2, y, w, h).build());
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
            case "FPS Boost" -> NikaClient.isFpsBoostEnabled();
            case "No Lag Preset" -> NikaClient.isNoLagEnabled();
            case "Auto Totem" -> NikaClient.isAutoTotemEnabled();
            default -> false;
        };
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, this.width, this.height, 0xCC0B0712);
        g.drawCenteredString(this.font, "VOID CLIENT", this.width / 2, 8, 0xFFD0A8FF);
        super.render(g, mx, my, delta);
    }
    @Override
    public boolean isPauseScreen() { return false; }
}