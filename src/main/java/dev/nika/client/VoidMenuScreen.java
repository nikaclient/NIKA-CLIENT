package dev.nika.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.awt.Desktop;
import net.fabricmc.loader.api.FabricLoader;

public final class VoidMenuScreen extends Screen {
    private int panelTop;

    public VoidMenuScreen() { super(Component.literal("VOID CLIENT")); }

    @Override
    protected void init() {
        int cx = this.width / 2;
        panelTop = Math.max(30, this.height / 2 - 155);
        int left = cx - 185, right = cx + 5, w = 180, h = 20, row = 25;

        addToggle(left, panelTop, w, h, "HUD", NikaClient.isHudEnabled(), NikaClient::toggleHud);
        addToggle(right, panelTop, w, h, "FPS Counter", NikaClient.isFpsEnabled(), NikaClient::toggleFps);
        addToggle(left, panelTop + row, w, h, "Coordinates", NikaClient.isCoordinatesEnabled(), NikaClient::toggleCoordinates);
        addToggle(right, panelTop + row, w, h, "Direction", NikaClient.isDirectionEnabled(), NikaClient::toggleDirection);
        addToggle(left, panelTop + row * 2, w, h, "Clock", NikaClient.isClockEnabled(), NikaClient::toggleClock);
        addToggle(right, panelTop + row * 2, w, h, "Compass / Minimap", NikaClient.isMinimapEnabled(), NikaClient::toggleMinimap);
        addToggle(left, panelTop + row * 3, w, h, "Custom FOV", NikaClient.isCustomFovEnabled(), NikaClient::toggleCustomFov);
        addToggle(right, panelTop + row * 3, w, h, "Storage ESP", NikaClient.isStorageEspEnabled(), NikaClient::toggleStorageEsp);
        addToggle(left, panelTop + row * 4, w, h, "FPS Boost", NikaClient.isFpsBoostEnabled(), NikaClient::toggleFpsBoost);
        addToggle(right, panelTop + row * 4, w, h, "No Lag Preset", NikaClient.isNoLagEnabled(), NikaClient::toggleNoLag);
        addToggle(left, panelTop + row * 5, w, h, "Auto Totem", NikaClient.isAutoTotemEnabled(), NikaClient::toggleAutoTotem);
        addToggle(right, panelTop + row * 5, w, h, "Crystal Assist", NikaClient.isCrystalAssistEnabled(), NikaClient::toggleCrystalAssist);
        addToggle(left, panelTop + row * 6, w, h, "Fast Anchor", NikaClient.isFastAnchorEnabled(), NikaClient::toggleFastAnchor);
        addToggle(right, panelTop + row * 6, w, h, "Fast Crystal", NikaClient.isFastCrystalEnabled(), NikaClient::toggleFastCrystal);
        addToggle(left, panelTop + row * 7, w, h, "Spear Boost Assist", NikaClient.isSpearBoostEnabled(), NikaClient::toggleSpearBoost);
        addToggle(right, panelTop + row * 7, w, h, "Spear Swap Assist", NikaClient.isSpearSwapEnabled(), NikaClient::toggleSpearSwap);
        addToggle(left, panelTop + row * 8, w, h, "Session Timer", NikaClient.isSessionTimerEnabled(), NikaClient::toggleSessionTimer);
        addToggle(right, panelTop + row * 8, w, h, "Armor Status", NikaClient.isArmorStatusEnabled(), NikaClient::toggleArmorStatus);

        int actionsY = panelTop + row * 9 + 8;
        this.addRenderableWidget(Button.builder(Component.literal("Installed Mods"), b ->
            this.minecraft.setScreen(new InstalledModsScreen(this)))
            .bounds(left, actionsY, w, h).build());
        this.addRenderableWidget(Button.builder(Component.literal("Add Waypoint (M)"), b ->
            NikaClient.addWaypoint(this.minecraft))
            .bounds(right, actionsY, w, h).build());
        this.addRenderableWidget(Button.builder(Component.literal("Resource Packs Folder"), b -> {
            try {
                var folder = FabricLoader.getInstance().getGameDir().resolve("resourcepacks");
                java.nio.file.Files.createDirectories(folder);
                Desktop.getDesktop().open(folder.toFile());
            } catch (Exception ignored) { }
        }).bounds(left, actionsY + row, w, h).build());
        this.addRenderableWidget(Button.builder(Component.literal("Save Config"), b -> {
            NikaClient.saveConfig();
            b.setMessage(Component.literal("Config Saved!"));
        }).bounds(right, actionsY + row, w, h).build());
        this.addRenderableWidget(Button.builder(Component.literal("CLOSE"), b -> this.onClose())
            .bounds(cx - 185, actionsY + row * 2, 370, h).build());
    }

    private void addToggle(int x, int y, int w, int h, String label, boolean enabled, Runnable toggle) {
        this.addRenderableWidget(Button.builder(Component.literal(label + ": " + (enabled ? "ON" : "OFF")), b -> {
            toggle.run();
            b.setMessage(Component.literal(label + ": " + (isEnabled(label) ? "ON" : "OFF")));
        }).bounds(x, y, w, h).build());
    }

    private boolean isEnabled(String label) {
        return switch (label) {
            case "HUD" -> NikaClient.isHudEnabled();
            case "FPS Counter" -> NikaClient.isFpsEnabled();
            case "Coordinates" -> NikaClient.isCoordinatesEnabled();
            case "Direction" -> NikaClient.isDirectionEnabled();
            case "Clock" -> NikaClient.isClockEnabled();
            case "Compass / Minimap" -> NikaClient.isMinimapEnabled();
            case "Custom FOV" -> NikaClient.isCustomFovEnabled();
            case "Storage ESP" -> NikaClient.isStorageEspEnabled();
            case "FPS Boost" -> NikaClient.isFpsBoostEnabled();
            case "No Lag Preset" -> NikaClient.isNoLagEnabled();
            case "Auto Totem" -> NikaClient.isAutoTotemEnabled();
            case "Crystal Assist" -> NikaClient.isCrystalAssistEnabled();
            case "Fast Anchor" -> NikaClient.isFastAnchorEnabled();
            case "Fast Crystal" -> NikaClient.isFastCrystalEnabled();
            case "Spear Boost Assist" -> NikaClient.isSpearBoostEnabled();
            case "Spear Swap Assist" -> NikaClient.isSpearSwapEnabled();
            case "Session Timer" -> NikaClient.isSessionTimerEnabled();
            case "Armor Status" -> NikaClient.isArmorStatusEnabled();
            default -> false;
        };
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, this.width, this.height, 0xD9080710);
        int cx = this.width / 2;
        int left = cx - 195, right = cx + 195;
        int bottom = panelTop + 25 * 12 + 5;
        g.fill(left - 2, panelTop - 30, right + 2, bottom, 0xFF8F5CFF);
        g.fill(left, panelTop - 28, right, bottom - 2, 0xF5100D18);
        g.fill(left, panelTop - 28, right, panelTop - 25, 0xFFD0A8FF);
        g.drawCenteredString(this.font, "VOID CLIENT", cx, panelTop - 20, 0xFFD0A8FF);
        g.drawCenteredString(this.font, "COMBAT  /  VISUALS  /  PERFORMANCE", cx, panelTop - 7, 0xFFB7A9C9);
        g.drawString(this.font, "VISUALS & PERFORMANCE", cx - 185, panelTop - 1, 0xFFB7A9C9);
        g.drawString(this.font, "COMBAT ASSISTS", cx - 185, panelTop + 4 * 25 - 1, 0xFFD0A8FF);
        super.render(g, mx, my, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
