package dev.nika.client;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class InstalledModsScreen extends Screen {
    private final Screen parent;
    private final List<ModContainer> mods = new ArrayList<>();

    public InstalledModsScreen(Screen parent) {
        super(Component.literal("Installed Mods"));
        this.parent = parent;
        mods.addAll(FabricLoader.getInstance().getAllMods());
        mods.sort(Comparator.comparing(m -> m.getMetadata().getName().toLowerCase()));
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.literal("Back"), b -> this.minecraft.setScreen(parent))
            .bounds(this.width / 2 - 100, this.height - 30, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        this.renderBackground(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, "INSTALLED MODS (" + mods.size() + ")", this.width / 2, 12, 0xFFD0A8FF);
        int y = 34;
        int max = Math.min(mods.size(), Math.max(0, (this.height - 72) / 14));
        for (int i = 0; i < max; i++) {
            ModContainer mod = mods.get(i);
            String line = mod.getMetadata().getName() + "  [" + mod.getMetadata().getId()
                + "]  " + mod.getMetadata().getVersion().getFriendlyString();
            g.drawString(this.font, line, Math.max(12, this.width / 2 - 180), y, 0xFFE8E0F0);
            y += 14;
        }
        if (mods.size() > max) g.drawCenteredString(this.font, "Showing first " + max + " mods",
            this.width / 2, this.height - 48, 0xFFB9A6CC);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}