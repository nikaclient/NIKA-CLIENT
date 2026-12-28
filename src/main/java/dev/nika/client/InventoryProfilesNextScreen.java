package dev.nika.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class InventoryProfilesNextScreen extends Screen {
    private final Screen parent;

    public InventoryProfilesNextScreen(Screen parent) {
        super(Component.literal("Inventory Profiles Next"));
        this.parent = parent;
    }

    private boolean loaded(String id) {
        return FabricLoader.getInstance().isModLoaded(id);
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("BACK TO VOID"), b -> minecraft.setScreen(parent))
            .bounds(width / 2 - 100, height - 34, 200, 22).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        int cx = width / 2;
        g.drawCenteredString(font, "INVENTORY PROFILES NEXT", cx, 24, 0xFFD4A5FF);
        g.drawCenteredString(font, "OPTIONAL INVENTORY UTILITY INTEGRATION", cx, 42, 0xFFB9A6CC);
        int y = 82;
        drawStatus(g, "Inventory Profiles Next", "inventoryprofilesnext", y); y += 24;
        drawStatus(g, "libIPN", "libipn", y); y += 24;
        drawStatus(g, "Fabric Language Kotlin", "fabric-language-kotlin", y); y += 24;
        drawStatus(g, "Mod Menu (optional)", "modmenu", y); y += 42;
        boolean present = loaded("inventoryprofilesnext");
        g.drawCenteredString(font, present
            ? "IPN detected. Its inventory tools are provided by the installed mod."
            : "IPN not detected. Install the separate mod and its required dependencies.",
            cx, y, present ? 0xFF79D6A3 : 0xFFFFCF78);
        y += 28;
        g.drawCenteredString(font, "Find its shortcuts in Options > Controls > Key Binds.", cx, y, 0xFFE8E0EF);
        y += 18;
        g.drawCenteredString(font, "Search for IPN to view the available inventory controls.", cx, y, 0xFFB9A6CC);
        y += 30;
        g.drawCenteredString(font, "VOID detects IPN; sorting and inventory actions remain handled by IPN.", cx, y, 0xFFB9A6CC);
        super.render(g, mouseX, mouseY, delta);
    }

    private void drawStatus(GuiGraphics g, String name, String id, int y) {
        boolean present = loaded(id);
        g.drawString(font, name, width / 2 - 150, y, 0xFFE8E0EF);
        g.drawString(font, present ? "DETECTED" : "NOT FOUND", width / 2 + 65, y,
            present ? 0xFF79D6A3 : 0xFFFFCF78);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
