package com.teamvisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Меню: ЛКМ включает, ПКМ или стрелка открывает настройки. */
public class MenuScreen extends Screen {

    private record Option(String key, String label, int min, int max, int step, String[] names, boolean color, boolean toggle) {
        void change(int direction) {
            int v = Config.get(key) + step * direction;
            if (v > max) v = min;
            if (v < min) v = max;
            Config.set(key, v);
            if (key.equals("theme")) Config.set("accentColor", THEMES[v][4]);
            if (key.equals("musicVolume") || key.equals("musicSpeed")) Music.apply();
        }
    }

    private record Module(String name, String key, Option... options) { }

    private record Row(Module module, Option option) { }

    private static Option color(String key, String label) { return new Option(key, label, 0, Config.COLOR_NAMES.length - 1, 1, null, true, false); }
    private static Option num(String key, String label, int min, int max, int step) { return new Option(key, label, min, max, step, null, false, false); }
    private static Option mode(String key, String label, String... names) { return new Option(key, label, 0, names.length - 1, 1, names, false, false); }
    private static Option toggle(String key, String label) { return new Option(key, label, 0, 1, 1, null, false, true); }

    private static final String[] THEME_NAMES = {"Dark", "Black", "Light", "Midnight", "Purple", "Ocean", "Forest", "Crimson", "Sakura", "Sunset"};
    // panel, row, hover, text, accent
    private static final int[][] THEMES = {
            {0x101018, 0x1A1A24, 0x2A2A38, 0xBBBBCC, 6}, {0x000000, 0x0E0E0E, 0x222222, 0xCCCCCC, 0},
            {0xE8E8EE, 0xD6D6E0, 0xC2C2D0, 0x202028, 6}, {0x0A0F2A, 0x141C42, 0x222D60, 0xC0CCFF, 16},
            {0x1A0A2A, 0x2A1442, 0x3E2060, 0xE0CCFF, 7}, {0x04202A, 0x0A3442, 0x104C60, 0xCCF4FF, 5},
            {0x0A2010, 0x12321C, 0x1C4A2A, 0xCCFFD8, 4}, {0x240808, 0x3A1010, 0x561818, 0xFFD0D0, 1},
            {0x2A1420, 0x442034, 0x62304C, 0xFFD8EA, 8}, {0x2A1408, 0x442210, 0x623218, 0xFFE0C8, 2}};

    private static final String[] TABS = {"Visuals", "Render", "PVP", "HUD", "Music", "Other"};
    private static final String[] MODES = {"One", "Gradient", "Rainbow"};
    private static final String[] SHAPE_STYLES = {"Matrix", "Solid", "Both"};

    private static final Module[][] COLUMNS = {
            {
                    new Module("Cone Hat", "hat", mode("hatStyle", "Style", SHAPE_STYLES), color("hatColor", "Color"), num("hatSize", "Size", 40, 90, 5)),
                    new Module("Enchant Color", "glint", color("glintColor", "Color"), num("glintPower", "Power", 20, 100, 20),
                            toggle("glintStatic", "Solid")),
                    new Module("Wings", "wings", mode("wingsStyle", "Style", SHAPE_STYLES), color("wingsColor", "Color"), num("wingsSize", "Size", 40, 100, 10)),
                    new Module("Katana", "katana", mode("katanaStyle", "Style", "Red", "Blue", "Sakura", "Void", "Gold")),
                    new Module("Walk Particles", "walk", mode("walkType", "Type", "Snow", "Stars", "Money"), color("walkColor", "Color"),
                            num("walkSize", "Size", 2, 10, 1), num("walkCount", "Count", 1, 4, 1)),
                    new Module("Trails", "trail", mode("trailStyle", "Style", "Ribbon", "Lines"), mode("trailMode", "Colors", MODES),
                            color("trailColor", "Color 1"), color("trailColor2", "Color 2"), num("trailLength", "Length", 10, 60, 5),
                            num("trailHeight", "Height", 10, 100, 10), num("trailAlpha", "Alpha", 20, 100, 10)),
                    new Module("Jump Circle", "jump", mode("jumpMode", "Colors", MODES), color("jumpColor", "Color 1"),
                            color("jumpColor2", "Color 2"), num("jumpSize", "Size", 6, 30, 2), num("jumpWidth", "Width", 1, 10, 1), num("jumpTime", "Time", 10, 40, 5), toggle("jumpFill", "Fill")),
                    new Module("Block Outline", "outline", color("outlineColor", "Color"), num("outlineWidth", "Width", 1, 8, 1),
                            num("outlineAlpha", "Opacity", 20, 100, 20), toggle("outlineFill", "Fill"), num("fillAlpha", "Fill Alpha", 10, 80, 10)),
                    new Module("Crosshair", "crosshair", color("crossColor", "Color"), num("crossSize", "Size", 2, 12, 1),
                            num("crossGap", "Gap", 0, 8, 1), num("crossThickness", "Thick", 1, 4, 1), toggle("crossDot", "Dot"))
            }, {
                    new Module("Item Position", "handCustom", num("handX", "Left/Right", -20, 20, 1), num("handY", "Up/Down", -20, 20, 1),
                            num("handZ", "Near/Far", -20, 20, 1), num("handScale", "Size", 50, 150, 10), num("tiltZ", "Tilt L/R", -90, 90, 5)),
                    new Module("Swing Anim", "swingAnim", mode("swingAnim", "Type", "OFF", "Swipe", "Slant")),
                    new Module("Custom Sky", "sky", color("skyColor", "Color")),
                    new Module("Sky Mix", "skyMix", mode("skyMixMode", "Type", "Fade", "Gradient", "Waves"), color("skyColor", "Color 1"),
                            color("skyColor2", "Color 2"), num("skyMixSpeed", "Speed", 1, 8, 1)),
                    new Module("Custom Fog", "fog", color("fogColor", "Color")),
                    new Module("FullBright", "fullBright")
            }, {
                    new Module("Hit Particles", "fx", color("fxColor", "Color"), toggle("fxPlayers", "Players"), toggle("fxMonsters", "Monsters"),
                            toggle("fxAnimals", "Animals"), toggle("fxSelf", "On me"), mode("fxShape", "Shape", "Star", "Square", "Cross"), num("fxCount", "Count", 5, 50, 5),
                            num("fxSize", "Size", 1, 10, 1), num("fxLife", "Time", 8, 40, 4),
                            num("fxSpread", "Spread", 1, 6, 1), toggle("fxGravity", "Gravity")),
                    new Module("Target HUD", "targetHud", color("hpColor", "HP Color")),
                    new Module("Potion HUD", "potions", color("potionColor", "Color")),
                    new Module("Target Meteors", "meteor", color("meteorColor", "Color"), num("meteorCount", "Count", 1, 6, 1),
                            num("meteorSpeed", "Speed", 1, 8, 1)),
                    new Module("Target Marker", "marker", mode("markerAnim", "Anim", "Spin", "Swing", "Pulse", "Still"),
                            num("markerSpeed", "Speed", 1, 8, 1), num("markerAlpha", "Alpha", 20, 100, 10),
                            color("markerColor", "Color"), num("markerSize", "Size", 20, 80, 10))
            }, {
                    new Module("HUD Style", null, toggle("hudGlass", "Glass"), color("hudColor", "Color"),
                            num("hudAlpha", "Alpha", 20, 100, 10), num("hudScale", "Size", 50, 150, 10)),
                    new Module("Function List", "list", color("listColor", "Color")),
                    new Module("Armor HUD", "armor"),
                    new Module("Inventory", "invColor"),
                    new Module("YOU INFO", "youInfo"),
                    new Module("Hotbar", "hotbar", color("hotbarSelect", "Select")),
                    new Module("Scoreboard", "scoreboard"),
                    new Module("Watermark", "watermark"),
                    new Module("Panel", "panel", color("panelColor", "Color"), color("panelText", "Text"), color("logoColor", "Logo"),
                            num("panelAlpha", "Opacity", 20, 100, 20), toggle("panelStats", "Stats")),
                    new Module("FPS", "fps"),
                    new Module("Coords", "coords")
            }, {
                    new Module("Play / Stop", "musicPlay", num("musicVolume", "Volume", 10, 100, 10), num("musicSpeed", "Speed %", 50, 200, 10)),
                    new Module("Previous", "musicPrev"),
                    new Module("Next", "musicNext"),
                    new Module("Music HUD", "musicHud")
            }, {
                    new Module("NoRender", "noRender"),
                    new Module("Screen Format", null, mode("aspect", "Ratio", "Auto", "4:3", "5:4", "16:10", "1:1")),
                    new Module("Take All (SP)", "takeAll"),
                    new Module("Menu Style", null, mode("theme", "Theme", THEME_NAMES), color("accentColor", "Accent"),
                            num("menuAlpha", "Alpha", 20, 100, 10), num("menuScale", "Size", 60, 130, 10), toggle("blur", "Blur"), toggle("glass", "Glass")),
                    new Module("Color Mix", "mix", color("mixColor", "2nd Color"), num("rainbowSpeed", "Speed", 1, 6, 1)),
                    new Module("Donate", "donate", mode("donateMode", "Send to", "Chat", "Me")),
                    new Module("Reset HUD", "resetHud")
            }};

    private static final Set<String> ACTIONS = Set.of("musicPlay", "musicPrev", "musicNext", "donate", "resetHud");

    /** Названия включённых функций для HUD */
    public static List<String> enabledNames() {
        List<String> names = new ArrayList<>();
        for (Module[] column : COLUMNS) {
            for (Module m : column) {
                if (m.key != null && !ACTIONS.contains(m.key) && !m.key.equals("list") && Config.on(m.key)) names.add(m.name);
            }
        }
        return names;
    }

    private static final int COLUMN = 108, GAP = 5, HEADER = 20, ROW = 16, VISIBLE = 10;
    private static final int TOTAL_W = COLUMN * 6 + GAP * 5, TOTAL_H = HEADER + ROW * VISIBLE + 4;
    private static final Set<String> EXPANDED = new HashSet<>();
    private static final int[] SCROLL = new int[6];
    private int draggedBar = -1;
    private boolean movingMenu;
    private int grabX, grabY;

    public MenuScreen() { super(Component.literal("Team Visuals")); }

    private List<Row> rows(int column) {
        List<Row> rows = new ArrayList<>();
        for (Module m : COLUMNS[column]) {
            rows.add(new Row(m, null));
            if (EXPANDED.contains(m.name)) for (Option o : m.options) rows.add(new Row(m, o));
        }
        return rows;
    }

    private int maxScroll(int c) { return Math.max(0, rows(c).size() - VISIBLE); }

    private float scale() {
        float fit = Math.min((width - 8f) / TOTAL_W, (height - 100f) / TOTAL_H);
        return Math.min(1f, fit) * Config.get("menuScale") / 100f;
    }

    private int left() { return (int) ((width / scale() - TOTAL_W) / 2) + Config.get("menuPosX"); }
    private int top() { return (int) ((height / scale() - TOTAL_H) / 2) + Config.get("menuPosY"); }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (Config.on("blur")) super.renderBackground(g, mouseX, mouseY, delta);
        else g.fill(0, 0, width, height, 0x50000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        float scale = scale();
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);
        boolean over = mx >= left() && mx < left() + TOTAL_W && my >= top() - 16 && my < top() + TOTAL_H;
        Hud.drag(mouseX, mouseY, over || draggedBar >= 0 || movingMenu);

        int[] theme = THEMES[Math.floorMod(Config.get("theme"), THEMES.length)];
        int accent = Config.color("accentColor");
        boolean glass = Config.on("glass");
        int alpha = Config.get("menuAlpha") * 255 / 100;

        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        Draw.center(g, "§lTeam Visuals", left() + TOTAL_W / 2, top() - 12, 0xFF000000 | accent);
        Draw.center(g, "ЛКМ: вкл/выкл   ПКМ или >: настройки", left() + TOTAL_W / 2, top() + TOTAL_H + 4, 0xFFAAAAAA);
        for (int c = 0; c < TABS.length; c++) {
            int x = left() + c * (COLUMN + GAP), y = top();
            Draw.round(g, x, y, COLUMN, TOTAL_H, 8, ((glass ? alpha / 2 : alpha) << 24) | theme[0]);
            if (glass) g.fill(x + 7, y, x + COLUMN - 7, y + 1, 0x90FFFFFF);
            Draw.center(g, TABS[c], x + COLUMN / 2, y + 6, 0xFF000000 | theme[3]);
            g.fill(x + 10, y + HEADER - 3, x + COLUMN - 10, y + HEADER - 2, 0xFF000000 | accent);

            List<Row> rows = rows(c);
            SCROLL[c] = Math.min(SCROLL[c], maxScroll(c));
            for (int i = 0; i < VISIBLE && SCROLL[c] + i < rows.size(); i++) {
                row(g, rows.get(SCROLL[c] + i), x + 3, y + HEADER + 2 + i * ROW, mx, my, accent, theme);
            }
            int track = ROW * VISIBLE;
            int thumb = Math.max(20, track * VISIBLE / Math.max(VISIBLE, rows.size()));
            int thumbY = y + HEADER + (maxScroll(c) == 0 ? 0 : (track - thumb) * SCROLL[c] / maxScroll(c));
            Draw.round(g, x + COLUMN - 7, y + HEADER, 4, track, 2, 0x60000000);
            Draw.round(g, x + COLUMN - 7, thumbY, 4, thumb, 2, 0xFF000000 | accent);
        }
        g.pose().popMatrix();

        String[] info = {"version - 2.0", "created - krifer", "name - teamvisuals", "data - 04.12.26"};
        for (int i = 0; i < info.length; i++) Draw.gradient(g, info[i], 4, 4 + i * 10, i * 0.6);
    }

    private void row(GuiGraphics g, Row row, int x, int y, int mx, int my, int accent, int[] theme) {
        Option o = row.option;
        int indent = o == null ? 0 : 6;
        int w = COLUMN - 12 - indent;
        x += indent;
        boolean hovered = mx >= x && mx < x + w && my >= y && my < y + ROW - 2;
        boolean enabled = o == null ? row.module.key != null && !ACTIONS.contains(row.module.key) && Config.get(row.module.key) != 0
                : o.toggle && Config.on(o.key);
        int background = ((Config.on("glass") ? 0x70 : 0xFF) << 24) | (enabled ? accent : (hovered ? theme[2] : theme[1]));
        int text = 0xFF000000 | (enabled ? 0xFFFFFF : theme[3]);
        Draw.round(g, x, y, w, ROW - 2, 5, background);
        String label = o == null ? row.module.name : o.label;
        // длинные названия слегка сжимаются, чтобы не налезать на стрелку
        int space = w - 14;
        int textWidth = font.width("§l" + label);
        float squeeze = textWidth > space ? space / (float) textWidth : 1f;
        g.pose().pushMatrix();
        g.pose().translate(x + 4, y + 3);
        g.pose().scale(squeeze, 1f);
        Draw.text(g, "§l" + label, 0, 0, text);
        g.pose().popMatrix();

        if (o == null) {
            if (row.module.options.length > 0) Draw.text(g, EXPANDED.contains(row.module.name) ? "v" : ">", x + w - 9, y + 3, text);
        } else if (o.color) {
            Draw.round(g, x + w - 12, y + 3, 8, 8, 4, Config.argb(o.key));
        } else if (!o.toggle) {
            String value = o.names == null ? String.valueOf(Config.get(o.key)) : o.names[Math.floorMod(Config.get(o.key), o.names.length)];
            Draw.text(g, value, x + w - 3 - font.width(value), y + 3, 0xFF000000 | theme[3]);
        }
    }

    @Override
    public void removed() {
        super.removed();
        Config.save();
        // паки переключаем после того, как меню закрылось
        minecraft.execute(Packs::apply);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int button = event.button();
        if (button != 0 && button != 1) return false;
        int mx = (int) (event.x() / scale()), my = (int) (event.y() / scale());
        if (button == 0 && my >= top() - 16 && my < top() && Math.abs(mx - (left() + TOTAL_W / 2)) < 60) {
            movingMenu = true;
            grabX = mx - Config.get("menuPosX");
            grabY = my - Config.get("menuPosY");
            return true;
        }
        for (int c = 0; c < TABS.length; c++) {
            int x = left() + c * (COLUMN + GAP), listTop = top() + HEADER;
            if (mx < x || mx >= x + COLUMN || my < listTop || my >= listTop + ROW * VISIBLE) continue;
            if (mx >= x + COLUMN - 9) {
                draggedBar = c;
                scrollTo(c, my);
                return true;
            }
            int index = SCROLL[c] + Math.max(0, my - listTop - 2) / ROW;
            List<Row> rows = rows(c);
            if (index >= rows.size()) return true;
            Row row = rows.get(index);
            if (row.option != null) {
                row.option.change(button == 0 ? 1 : -1);
                return true;
            }
            Module m = row.module;
            boolean arrow = mx >= x + COLUMN - 24;
            if (m.key == null || (m.options.length > 0 && (button == 1 || arrow))) {
                if (!EXPANDED.remove(m.name)) EXPANDED.add(m.name);
            } else if (m.key.equals("musicPlay")) {
                Music.toggle();
            } else if (m.key.equals("musicPrev")) {
                Music.skip(-1);
            } else if (m.key.equals("musicNext")) {
                Music.skip(1);
            } else if (m.key.equals("donate")) {
                String link = "Поддержать создателя: vk.com/kriferteam";
                if (Config.get("donateMode") == 0 && minecraft.player != null) minecraft.player.connection.sendChat(link);
                else TeamVisuals.say(link);
                onClose();
            } else if (m.key.equals("resetHud")) {
                Config.resetPositions();
            } else {
                Config.set(m.key, Config.get(m.key) == 0 ? 1 : 0);
            }
            return true;
        }
        return false;
    }

    private void scrollTo(int c, int my) {
        float part = (my - top() - HEADER) / (float) (ROW * VISIBLE);
        SCROLL[c] = Math.max(0, Math.min(maxScroll(c), Math.round(part * maxScroll(c))));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        int mx = (int) (event.x() / scale()), my = (int) (event.y() / scale());
        if (movingMenu) {
            Config.set("menuPosX", mx - grabX);
            Config.set("menuPosY", my - grabY);
        }
        if (draggedBar >= 0) scrollTo(draggedBar, my);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggedBar = -1;
        movingMenu = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int mx = (int) (x / scale());
        for (int c = 0; c < TABS.length; c++) {
            int cx = left() + c * (COLUMN + GAP);
            if (mx >= cx && mx < cx + COLUMN) SCROLL[c] = Math.max(0, Math.min(maxScroll(c), SCROLL[c] + (scrollY < 0 ? 1 : -1)));
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
