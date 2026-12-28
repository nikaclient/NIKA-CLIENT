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
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.tags.BlockTags;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.HashMap;
import java.util.Map;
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
    private static final List<BlockPos> waypoints = new ArrayList<>();
    private static KeyMapping addWaypointKey;
    private static boolean fpsBoostEnabled;
    private static boolean noLagEnabled;
    private static boolean autoTotemEnabled;
    private static boolean crystalAssistEnabled = true;
    private static boolean fastAnchorEnabled;
    private static boolean fastCrystalEnabled;
    private static boolean spearBoostEnabled;
    private static boolean spearSwapEnabled;
    private static boolean sessionTimerEnabled = true;
    private static boolean armorStatusEnabled = true;
    private static final Map<String, Boolean> moduleHudStatus = new HashMap<>();
    private static final Map<String, Integer> moduleHudDetail = new HashMap<>();
    private static final long sessionStartMillis = System.currentTimeMillis();
    private static int autoTotemTicks;
    private static boolean savedPerformanceOptions;
    private static int fpsRenderDistance = 8;
    private static int fpsSimulationDistance = 5;
    private static boolean fpsDisableEntityShadows = true;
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
        addWaypointKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.voidclient.add_waypoint", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (customFovEnabled && fovIncreaseKey.consumeClick()) {
                client.options.fov().set(Math.min(110, client.options.fov().get() + 5));
            }
            while (customFovEnabled && fovDecreaseKey.consumeClick()) {
                client.options.fov().set(Math.max(30, client.options.fov().get() - 5));
            }
            while (addWaypointKey.consumeClick()) addWaypoint(client);
            while (openMenuKey.consumeClick()) {
                if (client.screen instanceof VoidMenuScreen) client.setScreen(null);
                else if (client.screen == null) client.setScreen(new VoidMenuScreen());
            }
            applyPerformancePresets(client);
            if (autoTotemEnabled && ++autoTotemTicks >= 5) {
                autoTotemTicks = 0;
                equipTotemIfNeeded(client);
            }
            if (storageEspEnabled && ++scanTicks >= 10) {
                scanTicks = 0;
                scanNearbyStorage(client);
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("voidclient", "hud"),
            (graphics, deltaTracker) -> renderHud(graphics));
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
                    if (!client.level.hasChunkAt(pos)) continue;
                    BlockState state = client.level.getBlockState(pos);
                    String type = null;
                    if (state.is(Blocks.CHEST)) type = "Chest";
                    else if (state.is(Blocks.TRAPPED_CHEST)) type = "Trapped Chest";
                    else if (state.is(Blocks.ENDER_CHEST)) type = "Ender Chest";
                    else if (state.is(Blocks.BARREL)) type = "Barrel";
                    else if (state.is(BlockTags.SHULKER_BOXES)) type = "Shulker";
                    if (type != null && nearbyStorage.size() < 12) {
                        int distance = (int)Math.round(Math.sqrt(center.distSqr(pos)));
                        nearbyStorage.add(type + "  " + distance + "m  " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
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
            p.setProperty("fpsRenderDistance", Integer.toString(fpsRenderDistance));
            p.setProperty("fpsSimulationDistance", Integer.toString(fpsSimulationDistance));
            p.setProperty("fpsDisableEntityShadows", Boolean.toString(fpsDisableEntityShadows));
            p.setProperty("autoTotem", Boolean.toString(autoTotemEnabled));
            p.setProperty("crystalAssist", Boolean.toString(crystalAssistEnabled));
            p.setProperty("fastAnchor", Boolean.toString(fastAnchorEnabled));
            p.setProperty("fastCrystal", Boolean.toString(fastCrystalEnabled));
            p.setProperty("spearBoost", Boolean.toString(spearBoostEnabled));
            p.setProperty("spearSwap", Boolean.toString(spearSwapEnabled));
            p.setProperty("sessionTimer", Boolean.toString(sessionTimerEnabled));
            p.setProperty("armorStatus", Boolean.toString(armorStatusEnabled));
            for (var entry : moduleHudStatus.entrySet()) p.setProperty("moduleHud." + entry.getKey(), Boolean.toString(entry.getValue()));
            for (var entry : moduleHudDetail.entrySet()) p.setProperty("moduleDetail." + entry.getKey(), Integer.toString(entry.getValue()));
            p.setProperty("waypoints", waypoints.stream().map(pos -> pos.getX() + "," + pos.getY() + "," + pos.getZ()).reduce((a,b) -> a + ";" + b).orElse(""));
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
            try { fpsRenderDistance = Math.max(4, Math.min(16, Integer.parseInt(p.getProperty("fpsRenderDistance", "8")))); } catch (NumberFormatException ignored) { fpsRenderDistance = 8; }
            try { fpsSimulationDistance = Math.max(2, Math.min(8, Integer.parseInt(p.getProperty("fpsSimulationDistance", "5")))); } catch (NumberFormatException ignored) { fpsSimulationDistance = 5; }
            fpsDisableEntityShadows = Boolean.parseBoolean(p.getProperty("fpsDisableEntityShadows", "true"));
            autoTotemEnabled = Boolean.parseBoolean(p.getProperty("autoTotem", "false"));
            crystalAssistEnabled = Boolean.parseBoolean(p.getProperty("crystalAssist", "true"));
            fastAnchorEnabled = Boolean.parseBoolean(p.getProperty("fastAnchor", "false"));
            fastCrystalEnabled = Boolean.parseBoolean(p.getProperty("fastCrystal", "false"));
            spearBoostEnabled = Boolean.parseBoolean(p.getProperty("spearBoost", "false"));
            spearSwapEnabled = Boolean.parseBoolean(p.getProperty("spearSwap", "false"));
            sessionTimerEnabled = Boolean.parseBoolean(p.getProperty("sessionTimer", "true"));
            armorStatusEnabled = Boolean.parseBoolean(p.getProperty("armorStatus", "true"));
            moduleHudStatus.clear();
            for (String key : new String[]{"crystalAssist","fastAnchor","fastCrystal","spearBoost","spearSwap","fpsBoost","noLag","autoTotem","sessionTimer","armorStatus","storageEsp","customFov","minimap","fps","coordinates","direction","clock"}) moduleHudStatus.put(key, Boolean.parseBoolean(p.getProperty("moduleHud." + key, "true")));
            moduleHudDetail.clear();
            for (String key : new String[]{"crystalAssist","fastAnchor","fastCrystal","spearBoost","spearSwap","fpsBoost","noLag","autoTotem","sessionTimer","armorStatus","storageEsp","customFov","minimap","fps","coordinates","direction","clock","hud"}) {
                try { moduleHudDetail.put(key, Math.max(0, Math.min(2, Integer.parseInt(p.getProperty("moduleDetail." + key, "1"))))); }
                catch (NumberFormatException ignored) { moduleHudDetail.put(key, 1); }
            }
            waypoints.clear();
            for (String entry : p.getProperty("waypoints", "").split(";")) {
                if (entry.isBlank()) continue;
                try {
                    String[] xyz = entry.split(",");
                    if (xyz.length == 3) waypoints.add(new BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2])));
                } catch (NumberFormatException ignored) { }
            }
        } catch (Exception ignored) { }
    }

    public static void addWaypoint(Minecraft client) {
        if (client == null || client.player == null) return;
        BlockPos pos = client.player.blockPosition().immutable();
        if (waypoints.size() >= 20) waypoints.remove(0);
        waypoints.add(pos);
        saveConfig();
        client.player.displayClientMessage(Component.literal("§d[VOID] Waypoint saved: "
            + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()), true);
    }

    public static int getWaypointCount() { return waypoints.size(); }

    public static boolean isFpsBoostEnabled() { return fpsBoostEnabled; }
    public static void toggleFpsBoost() { fpsBoostEnabled = !fpsBoostEnabled; saveConfig(); }
    public static int getFpsRenderDistance() { return fpsRenderDistance; }
    public static void cycleFpsRenderDistance() { fpsRenderDistance = fpsRenderDistance >= 16 ? 4 : fpsRenderDistance + 2; saveConfig(); }
    public static int getFpsSimulationDistance() { return fpsSimulationDistance; }
    public static void cycleFpsSimulationDistance() { fpsSimulationDistance = fpsSimulationDistance >= 8 ? 2 : fpsSimulationDistance + 1; saveConfig(); }
    public static boolean isFpsDisableEntityShadows() { return fpsDisableEntityShadows; }
    public static void toggleFpsDisableEntityShadows() { fpsDisableEntityShadows = !fpsDisableEntityShadows; saveConfig(); }
    public static boolean isNoLagEnabled() { return noLagEnabled; }
    public static void toggleNoLag() { noLagEnabled = !noLagEnabled; saveConfig(); }
    public static boolean isAutoTotemEnabled() { return autoTotemEnabled; }
    public static boolean isCrystalAssistEnabled() { return crystalAssistEnabled; }
    public static void toggleCrystalAssist() { crystalAssistEnabled = !crystalAssistEnabled; saveConfig(); }
    public static boolean isFastAnchorEnabled() { return fastAnchorEnabled; }
    public static void toggleFastAnchor() { fastAnchorEnabled = !fastAnchorEnabled; saveConfig(); }
    public static boolean isFastCrystalEnabled() { return fastCrystalEnabled; }
    public static void toggleFastCrystal() { fastCrystalEnabled = !fastCrystalEnabled; saveConfig(); }
    public static boolean isModuleHudStatus(String key) { return moduleHudStatus.getOrDefault(key, true); }
    public static void toggleModuleHudStatus(String key) { moduleHudStatus.put(key, !isModuleHudStatus(key)); saveConfig(); }
    public static int getModuleHudDetail(String key) { return moduleHudDetail.getOrDefault(key, 1); }
    public static void cycleModuleHudDetail(String key) { moduleHudDetail.put(key, (getModuleHudDetail(key) + 1) % 3); saveConfig(); }
    public static String getModuleHudDetailName(String key) { return switch (getModuleHudDetail(key)) { case 0 -> "COMPACT"; case 2 -> "DETAILED"; default -> "NORMAL"; }; }
    public static boolean isSpearBoostEnabled() { return spearBoostEnabled; }
    public static void toggleSpearBoost() { spearBoostEnabled = !spearBoostEnabled; saveConfig(); }
    public static boolean isSpearSwapEnabled() { return spearSwapEnabled; }
    public static void toggleSpearSwap() { spearSwapEnabled = !spearSwapEnabled; saveConfig(); }
    public static boolean isSessionTimerEnabled() { return sessionTimerEnabled; }
    public static void toggleSessionTimer() { sessionTimerEnabled = !sessionTimerEnabled; saveConfig(); }
    public static boolean isArmorStatusEnabled() { return armorStatusEnabled; }
    public static void toggleArmorStatus() { armorStatusEnabled = !armorStatusEnabled; saveConfig(); }

    private static boolean isFastAnchorReady(Minecraft client) {
        if (client == null || client.player == null || client.level == null
            || !(client.hitResult instanceof BlockHitResult hit)) return false;
        if (!client.level.getBlockState(hit.getBlockPos()).is(Blocks.RESPAWN_ANCHOR)) return false;
        for (int slot = 0; slot < 9; slot++) {
            if (client.player.getInventory().getItem(slot).is(Items.GLOWSTONE)) return true;
        }
        return false;
    }

    private static boolean isFastCrystalReady(Minecraft client) {
        return isCrystalPlacementReady(client);
    }

    private static boolean isCrystalPlacementReady(Minecraft minecraft) {
        if (minecraft == null || minecraft.player == null || minecraft.level == null) return false;
        boolean hasCrystal = false;
        for (int slot = 0; slot < 9; slot++) {
            if (minecraft.player.getInventory().getItem(slot).is(Items.END_CRYSTAL)) { hasCrystal = true; break; }
        }
        if (!hasCrystal || !(minecraft.hitResult instanceof BlockHitResult hit)) return false;
        BlockState target = minecraft.level.getBlockState(hit.getBlockPos());
        return target.is(Blocks.OBSIDIAN) || target.is(Blocks.BEDROCK);
    }
    public static void toggleAutoTotem() { autoTotemEnabled = !autoTotemEnabled; saveConfig(); }

    private static void equipTotemIfNeeded(Minecraft client) {
        if (client == null || client.player == null || client.gameMode == null) return;
        if (!client.player.getOffhandItem().isEmpty()) return;
        var inventory = client.player.getInventory();
        for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
            if (!inventory.getItem(inventorySlot).is(Items.TOTEM_OF_UNDYING)) continue;
            int menuSlot = inventorySlot < 9 ? 36 + inventorySlot : inventorySlot;
            client.gameMode.handleInventoryMouseClick(
                client.player.containerMenu.containerId, menuSlot, 40, ClickType.SWAP, client.player);
            client.player.displayClientMessage(
                Component.literal("§d[VOID] Totem moved to offhand"), true);
            return;
        }
    }

    private static void applyPerformancePresets(Minecraft client) {
        if (client == null) return;
        if ((fpsBoostEnabled || noLagEnabled) && !savedPerformanceOptions) {
            oldRenderDistance = client.options.renderDistance().get();
            oldSimulationDistance = client.options.simulationDistance().get();
            oldEntityShadows = client.options.entityShadows().get();
            savedPerformanceOptions = true;
        }
        if (fpsBoostEnabled || noLagEnabled) {
            int renderCap = fpsBoostEnabled ? fpsRenderDistance : 16;
            if (noLagEnabled) renderCap = Math.min(renderCap, 6);
            int simulationCap = fpsBoostEnabled ? fpsSimulationDistance : 8;
            if (noLagEnabled) simulationCap = Math.min(simulationCap, 5);
            client.options.renderDistance().set(Math.min(client.options.renderDistance().get(), renderCap));
            client.options.simulationDistance().set(Math.min(client.options.simulationDistance().get(), simulationCap));
            if (fpsBoostEnabled && fpsDisableEntityShadows) client.options.entityShadows().set(false);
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
        int armorLines = armorStatusEnabled ? 4 : 0;
        int x = 10, y = 10;
        int purple = 0xFFD0A8FF, background = 0xE5100D18, white = 0xFFF4EFFA;
        int panelHeight = 28 + (lines + storageLines + armorLines) * 15;
        graphics.fill(x - 1, y - 1, x + 237, y + panelHeight + 1, 0xFF8F5CFF);
        graphics.fill(x, y, x + 236, y + panelHeight, background);
        graphics.fill(x, y, x + 236, y + 3, purple);
        graphics.drawString(minecraft.font, "VOID CLIENT", x + 9, y + 8, purple);
        graphics.drawString(minecraft.font, "LIVE HUD  /  1.21.11", x + 139, y + 8, 0xFFB7A9C9);
        graphics.fill(x + 8, y + 21, x + 228, y + 22, 0x665F4A70);
        y += 28;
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
        if (sessionTimerEnabled) {
            long elapsed = Math.max(0L, (System.currentTimeMillis() - sessionStartMillis) / 1000L);
            String duration = String.format(java.util.Locale.ROOT, "%02d:%02d:%02d", elapsed / 3600, (elapsed % 3600) / 60, elapsed % 60);
            graphics.drawString(minecraft.font, "SESSION: " + duration, x + 8, y + line++ * 15, white);
        }
        if (minimapEnabled) {
            String[] compass = {"S", "W", "N", "E"};
            int sector = Math.floorMod(Math.round(minecraft.player.getYRot() / 90f), 4);
            graphics.drawString(minecraft.font, "Compass: " + compass[sector] + " | "
                + compass[(sector + 1) % 4] + " | " + compass[(sector + 2) % 4],
                x + 8, y + line++ * 15, purple);
        }
        if (crystalAssistEnabled && isModuleHudStatus("crystalAssist")) {
            boolean ready = isCrystalPlacementReady(minecraft);
            graphics.drawString(minecraft.font, (getModuleHudDetail("crystalAssist") == 0 ? "CRYSTAL: " : "CRYSTAL ASSIST: ") + (ready ? "READY" : "WAITING"),
                x + 8, y + line++ * 15, ready ? 0xFF83E6B1 : 0xFFFFC45C);
        }
        if (fastAnchorEnabled && isModuleHudStatus("fastAnchor")) {
            boolean ready = isFastAnchorReady(minecraft);
            graphics.drawString(minecraft.font, (getModuleHudDetail("fastAnchor") == 0 ? "ANCHOR: " : "FAST ANCHOR: ") + (ready ? "READY" : (getModuleHudDetail("fastAnchor") == 2 ? "CHECK TARGET AND HOTBAR FOR GLOWSTONE" : "CHECK TARGET / GLOWSTONE")),
                x + 8, y + line++ * 15, ready ? 0xFF83E6B1 : 0xFFFFC45C);
        }
        if (fastCrystalEnabled && isModuleHudStatus("fastCrystal")) {
            boolean ready = isFastCrystalReady(minecraft);
            graphics.drawString(minecraft.font, (getModuleHudDetail("fastCrystal") == 0 ? "CRYSTAL: " : "FAST CRYSTAL: ") + (ready ? "READY" : (getModuleHudDetail("fastCrystal") == 2 ? "LOOK AT OBSIDIAN/BEDROCK WITH CRYSTAL IN HOTBAR" : "CHECK BASE / CRYSTAL")),
                x + 8, y + line++ * 15, ready ? 0xFF83E6B1 : 0xFFFFC45C);
        }
        if (storageEspEnabled) {
            graphics.drawString(minecraft.font, "NEARBY STORAGE  /  8m:", x + 8, y + line++ * 15, purple);
            for (int i = 0; i < Math.min(nearbyStorage.size(), 6); i++) {
                graphics.drawString(minecraft.font, nearbyStorage.get(i), x + 8, y + line++ * 15, white);
            }
        }
        if (armorStatusEnabled) {
            line = drawArmorLine(graphics, minecraft, x + 8, y, line, net.minecraft.world.entity.EquipmentSlot.HEAD, "HELMET", white);
            line = drawArmorLine(graphics, minecraft, x + 8, y, line, net.minecraft.world.entity.EquipmentSlot.CHEST, "CHEST", white);
            line = drawArmorLine(graphics, minecraft, x + 8, y, line, net.minecraft.world.entity.EquipmentSlot.LEGS, "LEGS", white);
            line = drawArmorLine(graphics, minecraft, x + 8, y, line, net.minecraft.world.entity.EquipmentSlot.FEET, "BOOTS", white);
        }
        if (minimapEnabled) renderMiniMap(graphics, minecraft, 260, 10);
        if (!waypoints.isEmpty()) {
            BlockPos target = waypoints.stream().min(java.util.Comparator.comparingDouble(pos -> minecraft.player.blockPosition().distSqr(pos))).orElse(waypoints.get(0));
            double distance = Math.sqrt(minecraft.player.blockPosition().distSqr(target));
            graphics.drawString(minecraft.font, "WAYPOINT: " + (int) distance + "m  (" + target.getX() + ", " + target.getY() + ", " + target.getZ() + ")", 260, 98, 0xFFD0A8FF);
        }
        int alertY = 112;
        if (!minecraft.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            graphics.drawString(minecraft.font, "TOTEM ALERT: Offhand empty", 260, alertY, 0xFFFFC45C);
            alertY += 13;
        }
        if (minecraft.player.fallDistance > 3.0f) {
            graphics.drawString(minecraft.font, "CLUTCH TIP: Check landing area", 260, alertY, 0xFFFFD65A);
        }
    }

    private static int drawArmorLine(GuiGraphics graphics, Minecraft minecraft, int x, int y, int line,
                                     net.minecraft.world.entity.EquipmentSlot slot, String label, int color) {
        var stack = minecraft.player.getItemBySlot(slot);
        String value;
        int textColor = color;
        if (stack.isEmpty()) {
            value = label + ": EMPTY";
            textColor = 0xFF8F8798;
        } else if (stack.isDamageableItem() && stack.getMaxDamage() > 0) {
            int remaining = Math.max(0, 100 - (stack.getDamageValue() * 100 / stack.getMaxDamage()));
            value = label + ": " + remaining + "%";
            if (remaining <= 15) textColor = 0xFFFF7777;
            else if (remaining <= 35) textColor = 0xFFFFC45C;
        } else {
            value = label + ": " + stack.getHoverName().getString();
        }
        graphics.drawString(minecraft.font, value, x, y + line * 15, textColor);
        return line + 1;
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
        for (BlockPos waypoint : waypoints) {
            int wx = waypoint.getX() - playerPos.getX();
            int wz = waypoint.getZ() - playerPos.getZ();
            if (Math.abs(wx) <= radius && Math.abs(wz) <= radius) {
                int px = x + (wx + radius) * cell;
                int py = y + (wz + radius) * cell;
                graphics.fill(px, py, px + cell - 1, py + cell - 1, 0xFFFF55D8);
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
        if (sessionTimerEnabled) count++;
        if (minimapEnabled) count++;
        if (crystalAssistEnabled) count++;
        if (fastAnchorEnabled) count++;
        if (fastCrystalEnabled) count++;
        return count;
    }
}