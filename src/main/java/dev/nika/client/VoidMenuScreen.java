package dev.nika.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.awt.Desktop;
import net.fabricmc.loader.api.FabricLoader;
import java.util.List;

public final class VoidMenuScreen extends Screen {
    private static final int PURPLE = 0xFFD4A5FF;
    private static final int MUTED = 0xFF9D91AF;
    private static final int PANEL = 0xF5120F1B;
    private static final int CARD = 0xFF211A2D;
    private static final int GREEN = 0xFF79D6A3;
    private String category = "COMBAT";
    private String selected = "Crystal Assist";
    private boolean settingsOpen;
    private int top, left, side, mainX, mainW;

    private record Module(String name, String group, String key, String description) {}
    private static final List<Module> MODULES = List.of(
        new Module("Crystal Assist","COMBAT","crystalAssist","نمایش آمادگی قرار دادن کریستال؛ بدون اجرای خودکار."),
        new Module("Fast Anchor","COMBAT","fastAnchor","بررسی نشانه‌گیری انکر و وجود گلوستون در هات‌بار."),
        new Module("Fast Crystal","COMBAT","fastCrystal","نمایش آماده بودن پایه و کریستال برای استفاده دستی."),
        new Module("Spear Boost","COMBAT","spearBoost","تنظیمات کمکی و نمایش وضعیت؛ بدون اجرای خودکار حرکت رزمی."),
        new Module("Spear Swap","COMBAT","spearSwap","تنظیمات کمکی و نمایش وضعیت؛ تعویض آیتم دستی باقی می‌ماند."),
        new Module("Auto Totem","COMBAT","autoTotem","وضعیت قابلیت موجود؛ تغییر عملکرد خودکار در این منو انجام نمی‌شود."),
        new Module("HUD","VISUALS","hud","نمایش یا مخفی کردن پنل اصلی VOID."),
        new Module("FPS Counter","VISUALS","fps","نمایش نرخ فریم."),
        new Module("Coordinates","VISUALS","coordinates","نمایش مختصات بازیکن."),
        new Module("Direction","VISUALS","direction","نمایش جهت نگاه."),
        new Module("Clock","VISUALS","clock","نمایش ساعت محلی."),
        new Module("Compass / Minimap","VISUALS","minimap","نمایش قطب‌نما و نقشه کوچک."),
        new Module("Storage ESP","VISUALS","storageEsp","فهرست صندوق‌ها و انبارهای نزدیک."),
        new Module("Session Timer","VISUALS","sessionTimer","مدت زمان نشست فعلی بازی."),
        new Module("Armor Status","VISUALS","armorStatus","نمایش وضعیت زره‌های پوشیده‌شده."),
        new Module("Custom FOV","VISUALS","customFov","فعال‌سازی کلیدهای تغییر میدان دید."),
        new Module("FPS Boost","PERFORMANCE","fpsBoost","پروفایل تنظیمات سبک‌تر برای رندر."),
        new Module("No Lag Preset","PERFORMANCE","noLag","کاهش فاصله رندر و شبیه‌سازی.")
    );

    public VoidMenuScreen() { super(Component.literal("VOID CLIENT")); }

    @Override protected void init() {
        clearWidgets();
        top = Math.max(12, (height - 330) / 2);
        left = Math.max(12, width / 2 - 300);
        side = 112;
        mainX = left + side + 12;
        mainW = Math.min(480, width - (mainX - left) - 24);
        int panelH = Math.min(360, height - 24);

        addRenderableWidget(Button.builder(Component.literal("COMBAT"), b -> { category="COMBAT"; settingsOpen=false; rebuild(); }).bounds(left+8,top+54,96,22).build());
        addRenderableWidget(Button.builder(Component.literal("VISUALS"), b -> { category="VISUALS"; settingsOpen=false; rebuild(); }).bounds(left+8,top+82,96,22).build());
        addRenderableWidget(Button.builder(Component.literal("PERFORMANCE"), b -> { category="PERFORMANCE"; settingsOpen=false; rebuild(); }).bounds(left+8,top+110,96,22).build());
        addRenderableWidget(Button.builder(Component.literal("SAVE CONFIG"), b -> { NikaClient.saveConfig(); b.setMessage(Component.literal("SAVED ✓")); }).bounds(left+8,top+panelH-58,96,22).build());
        addRenderableWidget(Button.builder(Component.literal("CLOSE"), b -> onClose()).bounds(left+8,top+panelH-30,96,22).build());

        if (!settingsOpen) {
            int y=top+48;
            for (Module m : MODULES) {
                if (!m.group.equals(category)) continue;
                final String name=m.name;
                addRenderableWidget(Button.builder(Component.literal(name+"  "+(enabled(name)?"ON":"OFF")), b -> {
                    toggle(name); rebuild();
                }).bounds(mainX+12,y,mainW-132,22).build());
                addRenderableWidget(Button.builder(Component.literal("SETTINGS  ›"), b -> {
                    selected=name; settingsOpen=true; rebuild();
                }).bounds(mainX+mainW-112,y,100,22).build());
                y+=29;
            }
        } else {
            Module m=find(selected);
            addRenderableWidget(Button.builder(Component.literal("‹ BACK TO "+category), b -> { settingsOpen=false; rebuild(); })
                .bounds(mainX+14,top+48,mainW-28,22).build());
            addRenderableWidget(Button.builder(Component.literal(selected+"  "+(enabled(selected)?"ON":"OFF")), b -> { toggle(selected); rebuild(); })
                .bounds(mainX+14,top+88,mainW-28,25).build());
            addRenderableWidget(Button.builder(Component.literal("HUD STATUS  "+(NikaClient.isModuleHudStatus(m.key)?"VISIBLE":"HIDDEN")), b -> {
                NikaClient.toggleModuleHudStatus(m.key); rebuild();
            }).bounds(mainX+14,top+126,mainW-28,25).build());
            addRenderableWidget(Button.builder(Component.literal("HUD DETAIL  "+NikaClient.getModuleHudDetailName(m.key)+"  CYCLE"), b -> {
                NikaClient.cycleModuleHudDetail(m.key); rebuild();
            }).bounds(mainX+14,top+164,mainW-28,25).build());
            if (m.key.equals("fpsBoost")) {
                addRenderableWidget(Button.builder(Component.literal("RENDER DISTANCE CAP  "+NikaClient.getFpsRenderDistance()+"  CYCLE"), b -> {
                    NikaClient.cycleFpsRenderDistance(); rebuild();
                }).bounds(mainX+14,top+202,mainW-28,23).build());
                addRenderableWidget(Button.builder(Component.literal("SIMULATION DISTANCE CAP  "+NikaClient.getFpsSimulationDistance()+"  CYCLE"), b -> {
                    NikaClient.cycleFpsSimulationDistance(); rebuild();
                }).bounds(mainX+14,top+232,mainW-28,23).build());
                addRenderableWidget(Button.builder(Component.literal("DISABLE ENTITY SHADOWS  "+(NikaClient.isFpsDisableEntityShadows()?"ON":"OFF")), b -> {
                    NikaClient.toggleFpsDisableEntityShadows(); rebuild();
                }).bounds(mainX+14,top+262,mainW-28,23).build());
            }
        }

        if (!settingsOpen && category.equals("VISUALS")) {
            int thirdW = (mainW - 32) / 3;
            addRenderableWidget(Button.builder(Component.literal("INSTALLED MODS"), b -> minecraft.setScreen(new InstalledModsScreen(this)))
                .bounds(mainX+12,top+panelH-38,thirdW,22).build());
            addRenderableWidget(Button.builder(Component.literal("ADD WAYPOINT"), b -> NikaClient.addWaypoint(minecraft))
                .bounds(mainX+16+thirdW,top+panelH-38,thirdW,22).build());
            addRenderableWidget(Button.builder(Component.literal("IPN STATUS"), b -> minecraft.setScreen(new InventoryProfilesNextScreen(this)))
                .bounds(mainX+20+thirdW*2,top+panelH-38,thirdW,22).build());
        }
        if (!settingsOpen && category.equals("PERFORMANCE")) {
            addRenderableWidget(Button.builder(Component.literal("RESOURCE PACKS"), b -> {
                try { var folder=FabricLoader.getInstance().getGameDir().resolve("resourcepacks"); java.nio.file.Files.createDirectories(folder); Desktop.getDesktop().open(folder.toFile()); } catch(Exception ignored) {}
            }).bounds(mainX+12,top+panelH-38,mainW-24,22).build());
        }
    }

    private void rebuild() { init(); }
    private Module find(String name) { return MODULES.stream().filter(m -> m.name.equals(name)).findFirst().orElse(MODULES.get(0)); }

    private boolean enabled(String n) {
        return switch(n) {
            case "Crystal Assist" -> NikaClient.isCrystalAssistEnabled();
            case "Fast Anchor" -> NikaClient.isFastAnchorEnabled();
            case "Fast Crystal" -> NikaClient.isFastCrystalEnabled();
            case "Spear Boost" -> NikaClient.isSpearBoostEnabled();
            case "Spear Swap" -> NikaClient.isSpearSwapEnabled();
            case "Auto Totem" -> NikaClient.isAutoTotemEnabled();
            case "HUD" -> NikaClient.isHudEnabled();
            case "FPS Counter" -> NikaClient.isFpsEnabled();
            case "Coordinates" -> NikaClient.isCoordinatesEnabled();
            case "Direction" -> NikaClient.isDirectionEnabled();
            case "Clock" -> NikaClient.isClockEnabled();
            case "Compass / Minimap" -> NikaClient.isMinimapEnabled();
            case "Storage ESP" -> NikaClient.isStorageEspEnabled();
            case "Session Timer" -> NikaClient.isSessionTimerEnabled();
            case "Armor Status" -> NikaClient.isArmorStatusEnabled();
            case "Custom FOV" -> NikaClient.isCustomFovEnabled();
            case "FPS Boost" -> NikaClient.isFpsBoostEnabled();
            case "No Lag Preset" -> NikaClient.isNoLagEnabled();
            default -> false;
        };
    }

    private void toggle(String n) {
        switch(n) {
            case "Crystal Assist" -> NikaClient.toggleCrystalAssist();
            case "Fast Anchor" -> NikaClient.toggleFastAnchor();
            case "Fast Crystal" -> NikaClient.toggleFastCrystal();
            case "Spear Boost" -> NikaClient.toggleSpearBoost();
            case "Spear Swap" -> NikaClient.toggleSpearSwap();
            case "Auto Totem" -> NikaClient.toggleAutoTotem();
            case "HUD" -> NikaClient.toggleHud();
            case "FPS Counter" -> NikaClient.toggleFps();
            case "Coordinates" -> NikaClient.toggleCoordinates();
            case "Direction" -> NikaClient.toggleDirection();
            case "Clock" -> NikaClient.toggleClock();
            case "Compass / Minimap" -> NikaClient.toggleMinimap();
            case "Storage ESP" -> NikaClient.toggleStorageEsp();
            case "Session Timer" -> NikaClient.toggleSessionTimer();
            case "Armor Status" -> NikaClient.toggleArmorStatus();
            case "Custom FOV" -> NikaClient.toggleCustomFov();
            case "FPS Boost" -> NikaClient.toggleFpsBoost();
            case "No Lag Preset" -> NikaClient.toggleNoLag();
        }
    }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0,0,width,height,0xD9080610);
        int panelH=Math.min(360,height-24);
        g.fill(left-2,top-2,left+side+mainW+16,top+panelH+2,0xFF9B64E8);
        g.fill(left,top,left+side+mainW+12,top+panelH,0xF50D0A14);
        g.fill(left,top,left+side+mainW+12,top+3,PURPLE);
        g.fill(left+side+6,top+12,left+side+8,top+panelH-12,0xFF493454);
        g.drawString(font,"VOID",left+12,top+16,PURPLE);
        g.drawString(font,"CLIENT  /  1.21.11",left+52,top+16,0xFFE9DDF5);
        g.drawString(font,"MODULES",left+12,top+38,MUTED);
        g.drawString(font,category,left+side+18,top+18,PURPLE);
        g.drawString(font,settingsOpen?"MODULE SETTINGS":"SELECT A MODULE",left+side+18,top+32,MUTED);
        if(settingsOpen) {
            Module m=find(selected);
            g.fill(mainX+12,top+205,mainX+mainW,top+277,CARD);
            g.drawString(font,m.name,left+side+24,top+217,PURPLE);
            g.drawString(font,m.description,left+side+24,top+236,0xFFE8E0EF);
            g.drawString(font,"HUD detail: "+NikaClient.getModuleHudDetailName(m.key),left+side+24,top+258,MUTED);
            if(m.key.equals("spearBoost") || m.key.equals("spearSwap"))
                g.drawString(font,"Manual assist only - no automated combat actions.",left+side+24,top+294,0xFFFFCF78);
        } else {
            int count=(int)MODULES.stream().filter(m->m.group.equals(category)).count();
            g.drawString(font,count+" MODULES",left+side+18,top+panelH-18,MUTED);
        }
        super.render(g,mx,my,delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}