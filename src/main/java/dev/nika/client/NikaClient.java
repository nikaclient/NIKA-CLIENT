package dev.nika.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.nio.file.Files;
import java.nio.file.Path;

public class NikaClient implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static boolean fpsEnabled = true;
    private static boolean coordinatesEnabled = true;
    private static boolean directionEnabled = true;
    private static boolean clockEnabled = true;
    private static boolean minimapEnabled = true;
    private static boolean customFovEnabled = true;
    private static boolean storageEspEnabled = true;
    private static final List<String> nearbyStorage = new ArrayList<>();
    private static int scanTicks;
    private static int anchorScanTicks;
    private static BlockPos nearbyThreatAnchor;
    private static BlockPos lastAlertedAnchor;
    private static boolean autoAnchorDefenceActive;
    private static int previousSelectedSlot = -1;
    private static boolean fpsBoostEnabled;
    private static boolean noLagEnabled;
    private static boolean savedPerformanceOptions;
    private static int oldRenderDistance, oldSimulationDistance;
    private static boolean oldEntityShadows;
    private static KeyMapping openMenuKey;
    private static KeyMapping fovIncreaseKey;
    private static KeyMapping fovDecreaseKey;

    @Override
    public void onInitializeClient() {
        loadConfig();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.voidclient.open_menu", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        fovIncreaseKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.voidclient.fov_increase", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_BRACKET, KeyMapping.Category.MISC));
        fovDecreaseKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.voidclient.fov_decrease", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_BRACKET, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (customFovEnabled && fovIncreaseKey.consumeClick()) {
                client.options.fov().set(Math.min(110, client.options.fov().get() + 5));
            }
            while (customFovEnabled && fovDecreaseKey.consumeClick()) {
                client.options.fov().set(Math.max(30, client.options.fov().get() - 5));
            }
            while (openMenuKey.consumeClick()) {
                if (client.screen instanceof VoidMenuScreen) client.setScreen(null);
                else if (client.screen == null) client.setScreen(new VoidMenuScreen());
            }
            applyPerformancePresets(client);
            if (storageEspEnabled && ++scanTicks >= 10) {
                scanTicks = 0;
                scanNearbyStorage(client);
            }
            if (++anchorScanTicks >= 2) {
                anchorScanTicks = 0;
                scanForThreatAnchor(client);
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("voidclient", "hud"),
            (graphics, deltaTracker) -> renderHud(graphics));
    }

    private static void scanForThreatAnchor(Minecraft client) {
        nearbyThreatAnchor = null;
        if (client.level == null || client.player == null || client.level.dimension() != Level.OVERWORLD) {
            lastAlertedAnchor = null;
            return;
        }
        BlockPos center = client.player.blockPosition();
        int radius = 6;
        double closest = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > radius * radius) continue;
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!client.level.hasChunkAt(pos)) continue;
                    if (!client.level.getBlockState(pos).is(Blocks.RESPAWN_ANCHOR)) continue;
                    double distance = center.distSqr(pos);
                    if (distance < closest) {
                        closest = distance;
                        nearbyThreatAnchor = pos.immutable();
                    }
                }
            }
        }
        if (nearbyThreatAnchor != null) {
            if (!nearbyThreatAnchor.equals(lastAlertedAnchor)) {
                client.player.displayClientMessage(
                    Component.literal("§c[VOID] ANCHOR ALERT: Sneak + Glowstone selected"), true);
                lastAlertedAnchor = nearbyThreatAnchor;
            }
            // Defensive convenience only: crouch and select Glowstone if it is already on the hotbar.
            client.options.keyShift.setDown(true);
            autoAnchorDefenceActive = true;
            for (int slot = 0; slot < 9; slot++) {
                if (client.player.getInventory().getItem(slot).is(Items.GLOWSTONE)) {
                    client.player.getInventory().setSelectedSlot(slot);
                    break;
                }
            }
        } else {
            if (autoAnchorDefenceActive) {
                client.options.keyShift.setDown(false);
                autoAnchorDefenceActive = false;
            }
            lastAlertedAnchor = null;
        }
    }

    private static void scanNearbyStorage(Minecraft client) {
        nearbyStorage.clear();
        if (client.level == null || client.player == null) return;
        BlockPos center = client.player.blockPosition();
        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = -6; dy <= 6; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    if (dx * dx + dy * dy + dz * dz > 64) continue;
                    BlockPos pos = center.offset(dx, dy, dz);
                    BlockState state = client.level.getBlockState(pos);
                    String type = null;
                    if (state.is(Blocks.CHEST)) type = "Chest";
                    else if (state.is(Blocks.TRAPPED_CHEST)) type = "Trapped Chest";
                    else if (state.is(Blocks.ENDER_CHEST)) type = "Ender Chest";
                    else if (state.is(Blocks.BARREL)) type = "Barrel";
                    else if (state.is(BlockTags.SHULKER_BOXES)) type = "Shulker";
                    if (type != null && nearbyStorage.size() < 12) {
                        nearbyStorage.add(type + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
                    }
                }
            }
        }
    }

    public static void saveConfig() {
        try {
            Properties p = new Properties();
            p.setProperty("hud", Boolean.toString(hudEnabled));
            p.setProperty("fps", Boolean.toString(fpsEnabled));
            p.setProperty("coordinates", Boolean.toString(coordinatesEnabled));
            p.setProperty("direction", Boolean.toString(directionEnabled));
            p.setProperty("clock", Boolean.toString(clockEnabled));
            p.setProperty("compass", Boolean.toString(minimapEnabled));
            p.setProperty("customFov", Boolean.toString(customFovEnabled));
            p.setProperty("storageEsp", Boolean.toString(storageEspEnabled));
            p.setProperty("fpsBoost", Boolean.toString(fpsBoostEnabled));
            p.setProperty("noLag", Boolean.toString(noLagEnabled));
            Path file = FabricLoader.getInstance().getConfigDir().resolve("voidclient.properties");
            try (var out = Files.newOutputStream(file)) { p.store(out, "VOID CLIENT settings"); }
        } catch (Exception ignored) { }
    }
    private static void loadConfig() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("voidclient.properties");
        if (!Files.exists(file)) return;
        try (var in = Files.newInputStream(file)) {
            Properties p = new Properties();
            p.load(in);
            hudEnabled = Boolean.parseBoolean(p.getProperty("hud", "true"));
            fpsEnabled = Boolean.parseBoolean(p.getProperty("fps", "true"));
            coordinatesEnabled = Boolean.parseBoolean(p.getProperty("coordinates", "true"));
            directionEnabled = Boolean.parseBoolean(p.getProperty("direction", "true"));
            clockEnabled = Boolean.parseBoolean(p.getProperty("clock", "true"));
            minimapEnabled = Boolean.parseBoolean(p.getProperty("compass", "true"));
            customFovEnabled = Boolean.parseBoolean(p.getProperty("customFov", "true"));
            storageEspEnabled = Boolean.parseBoolean(p.getProperty("storageEsp", "true"));
            fpsBoostEnabled = Boolean.parseBoolean(p.getProperty("fpsBoost", "false"));
            noLagEnabled = Boolean.parseBoolean(p.getProperty("noLag", "false"));
        } catch (Exception ignored) { }
    }

    public static boolean isFpsBoostEnabled() { return fpsBoostEnabled; }
    public static void toggleFpsBoost() { fpsBoostEnabled = !fpsBoostEnabled; saveConfig(); }
    public static boolean isNoLagEnabled() { return noLagEnabled; }
    public static void toggleNoLag() { noLagEnabled = !noLagEnabled; saveConfig(); }

    private static void applyPerformancePresets(Minecraft client) {
        if (client == null) return;
        if ((fpsBoostEnabled || noLagEnabled) && !savedPerformanceOptions) {
            oldRenderDistance = client.options.renderDistance().get();
            oldSimulationDistance = client.options.simulationDistance().get();
            oldEntityShadows = client.options.entityShadows().get();
            savedPerformanceOptions = true;
        }
        if (fpsBoostEnabled || noLagEnabled) {
            client.options.renderDistance().set(Math.min(client.options.renderDistance().get(), noLagEnabled ? 6 : 8));
            client.options.simulationDistance().set(Math.min(client.options.simulationDistance().get(), 5));
            if (fpsBoostEnabled) {
                client.options.entityShadows().set(false);
            }
        } else if (savedPerformanceOptions) {
            client.options.renderDistance().set(oldRenderDistance);
            client.options.simulationDistance().set(oldSimulationDistance);
            client.options.entityShadows().set(oldEntityShadows);
            savedPerformanceOptions = false;
        }
    }

    public static boolean isHudEnabled() { return hudEnabled; }
    public static void toggleHud() { hudEnabled = !hudEnabled; saveConfig(); }
    public static boolean isFpsEnabled() { return fpsEnabled; }
    public static void toggleFps() { fpsEnabled = !fpsEnabled; saveConfig(); }
    public static boolean isCoordinatesEnabled() { return coordinatesEnabled; }
    public static void toggleCoordinates() { coordinatesEnabled = !coordinatesEnabled; saveConfig(); }
    public static boolean isDirectionEnabled() { return directionEnabled; }
    public static void toggleDirection() { directionEnabled = !directionEnabled; saveConfig(); }
    public static boolean isClockEnabled() { return clockEnabled; }
    public static void toggleClock() { clockEnabled = !clockEnabled; saveConfig(); }
    public static boolean isMinimapEnabled() { return minimapEnabled; }
    public static void toggleMinimap() { minimapEnabled = !minimapEnabled; saveConfig(); }
    public static boolean isCustomFovEnabled() { return customFovEnabled; }
    public static void toggleCustomFov() { customFovEnabled = !customFovEnabled; saveConfig(); }
    public static boolean isStorageEspEnabled() { return storageEspEnabled; }
    public static void toggleStorageEsp() { storageEspEnabled = !storageEspEnabled; saveConfig(); }

    private static void renderHud(GuiGraphics graphics) {
        if (!hudEnabled) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        int lines = enabledLineCount();
        int storageLines = storageEspEnabled ? Math.min(nearbyStorage.size(), 6) + 1 : 0;
        int x = 10, y = 10;
        int purple = 0xFFD0A8FF, background = 0xCC160F22, white = 0xFFFFFFFF;
        graphics.fill(x, y, x + 210, y + 22 + (lines + storageLines) * 15, background);
        graphics.fill(x, y, x + 210, y + 2, purple);
        graphics.drawString(minecraft.font, "VOID CLIENT", x + 8, y + 8, purple);
        y += 24;
        int line = 0;
        if (fpsEnabled) graphics.drawString(minecraft.font, "FPS: " + minecraft.getFps(), x + 8, y + line++ * 15, white);
        if (coordinatesEnabled) graphics.drawString(minecraft.font,
            "XYZ: " + (int)minecraft.player.getX() + " " + (int)minecraft.player.getY() + " " + (int)minecraft.player.getZ(),
            x + 8, y + line++ * 15, white);
        if (directionEnabled) {
            Direction facing = minecraft.player.getDirection();
            graphics.drawString(minecraft.font, "Facing: " + facing.getName().toUpperCase(), x + 8, y + line++ * 15, white);
        }
        if (clockEnabled) graphics.drawString(minecraft.font,
            "Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
            x + 8, y + line++ * 15, white);
        if (minimapEnabled) {
            String[] compass = {"S", "W", "N", "E"};
            int sector = Math.floorMod(Math.round(minecraft.player.getYRot() / 90f), 4);
            graphics.drawString(minecraft.font, "Compass: " + compass[sector] + " | "
                + compass[(sector + 1) % 4] + " | " + compass[(sector + 2) % 4],
                x + 8, y + line++ * 15, purple);
        }
        if (storageEspEnabled) {
            graphics.drawString(minecraft.font, "Storage ESP (8 blocks):", x + 8, y + line++ * 15, purple);
            for (int i = 0; i < Math.min(nearbyStorage.size(), 6); i++) {
                graphics.drawString(minecraft.font, nearbyStorage.get(i), x + 8, y + line++ * 15, white);
            }
        }
        if (minimapEnabled) renderMiniMap(graphics, minecraft, 230, 10);
        int alertY = 112;
        if (!minecraft.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            graphics.drawString(minecraft.font, "TOTEM ALERT: Offhand empty", 230, alertY, 0xFFFFC45C);
            alertY += 13;
        }
        if (nearbyThreatAnchor != null) {
            graphics.drawString(minecraft.font, "AUTO SAFE ANCHOR: THREAT NEARBY", 230, alertY, 0xFFFF6B6B);
            alertY += 13;
            graphics.drawString(minecraft.font, "Anchor: " + nearbyThreatAnchor.getX() + " "
                + nearbyThreatAnchor.getY() + " " + nearbyThreatAnchor.getZ(), 230, alertY, 0xFFFFC4C4);
            alertY += 13;
        }
        if (minecraft.player.fallDistance > 3.0f) {
            graphics.drawString(minecraft.font, "CLUTCH TIP: Check landing area", 230, alertY, 0xFFFFD65A);
        }
    }

    private static void renderMiniMap(GuiGraphics graphics, Minecraft minecraft, int x, int y) {
        if (minecraft.level == null || minecraft.player == null) return;
        int cell = 7;
        int radius = 5;
        BlockPos playerPos = minecraft.player.blockPosition();
        graphics.fill(x - 3, y - 3, x + (radius * 2 + 1) * cell + 3,
            y + (radius * 2 + 1) * cell + 3, 0xCC160F22);
        graphics.fill(x - 3, y - 3, x + (radius * 2 + 1) * cell + 3, y - 1, 0xFFD0A8FF);
        for (int dz = -radius; dz <= radius; dz++) {
            for (int dx = -radius; dx <= radius; dx++) {
                BlockPos pos = playerPos.offset(dx, -1, dz);
                int color = 0xFF393342;
                if (minecraft.level.hasChunkAt(pos)) {
                    BlockState state = minecraft.level.getBlockState(pos);
                    if (state.is(Blocks.WATER)) color = 0xFF356FA8;
                    else if (state.is(BlockTags.LEAVES)) color = 0xFF39734A;
                    else if (state.isAir()) color = 0xFF24202B;
                    else if (state.is(Blocks.LAVA)) color = 0xFFB65326;
                    else color = 0xFF77717F;
                }
                int px = x + (dx + radius) * cell;
                int py = y + (dz + radius) * cell;
                graphics.fill(px, py, px + cell - 1, py + cell - 1, color);
            }
        }
        int centerX = x + radius * cell;
        int centerY = y + radius * cell;
        graphics.fill(centerX + 1, centerY, centerX + cell - 1, centerY + cell, 0xFFFFD65A);
        graphics.fill(centerX, centerY + 1, centerX + cell, centerY + cell - 1, 0xFFFFD65A);
        graphics.drawString(minecraft.font, "N", x + radius * cell + 2, y + (radius * 2 + 1) * cell + 4, 0xFFFFFFFF);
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