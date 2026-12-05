package com.teamvisuals.visuals;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** ЛКМ по функции - вкл/выкл, ПКМ (или стрелка) - её настройки выезжают вниз. */
public class VisualsMenu extends GuiScreen {

    private static class Option {
        final String key, label;
        final int min, max, step;
        final String[] names; // подписи значений, если есть
        final boolean color, toggle;

        Option(String key, String label, int min, int max, int step, String[] names, boolean color, boolean toggle) {
            this.key = key; this.label = label; this.min = min; this.max = max; this.step = step;
            this.names = names; this.color = color; this.toggle = toggle;
        }

        void change(int direction) {
            int v = Settings.get(key) + step * direction;
            if (v > max) v = min;
            if (v < min) v = max;
            Settings.set(key, v);
            // Новая тема сразу ставит подходящий цвет акцента
            if (key.equals("theme")) Settings.set("accentColor", Theme.current().accent);
        }
    }

    private static class Module {
        final String name, key; // key == null: только настройки
        final Option[] options;

        Module(String name, String key, Option... options) {
            this.name = name; this.key = key; this.options = options;
        }
    }

    // Строка в колонке: либо сама функция, либо одна из её настроек
    private static class Row {
        final Module module;
        final Option option;

        Row(Module module, Option option) {
            this.module = module; this.option = option;
        }
    }

    private static Option color(String key, String label) {
        return new Option(key, label, 0, Settings.COLOR_NAMES.length - 1, 1, null, true, false);
    }
    private static Option number(String key, String label, int min, int max, int step) {
        return new Option(key, label, min, max, step, null, false, false);
    }
    private static Option mode(String key, String label, int min, String[] names) {
        return new Option(key, label, min, names.length - 1, 1, names, false, false);
    }
    private static Option toggle(String key, String label) {
        return new Option(key, label, 0, 1, 1, null, false, true);
    }

    private static final String[] TABS = {"Visuals", "Render", "PVP", "HUD", "Music", "Other"};

    private static Module[][] columns;

    private static Module[][] columns() {
        if (columns != null) return columns;
        String[] themes = new String[Theme.ALL.length];
        for (int i = 0; i < themes.length; i++) themes[i] = Theme.ALL[i].name;

        columns = new Module[][]{
                { // Visuals
                        new Module("Cone Hat", "hat", mode("hatStyle", "Style", 0, ConeHat.STYLES),
                                color("hatColor", "Color"), number("hatSize", "Size", 40, 90, 5)),
                        new Module("Enchant Color", "glint", color("glintColor", "Color"), number("glintPower", "Power", 20, 100, 20), toggle("glintStatic", "Solid")),
                        new Module("Wings", "wings", mode("wingsStyle", "Style", 0, Wings.STYLES), color("wingsColor", "Color"),
                                number("wingsSize", "Size", 40, 100, 10)),
                        new Module("Katana", "katana", mode("katanaStyle", "Style", 0, Katana.STYLES)),
                        new Module("Walk Particles", "walk", mode("walkType", "Type", 0, WorldFx.WALK), color("walkColor", "Color"),
                                number("walkSize", "Size", 2, 10, 1), number("walkCount", "Count", 1, 4, 1)),
                        new Module("Trails", "trail", mode("trailStyle", "Style", 0, WorldFx.TRAILS), mode("trailMode", "Colors", 0, WorldFx.COLOR_MODES),
                                color("trailColor", "Color 1"), color("trailColor2", "Color 2"), number("trailLength", "Length", 10, 60, 5),
                                number("trailHeight", "Height", 10, 100, 10), number("trailAlpha", "Alpha", 20, 100, 10)),
                        new Module("Jump Circle", "jump", mode("jumpMode", "Colors", 0, WorldFx.COLOR_MODES), color("jumpColor", "Color 1"),
                                color("jumpColor2", "Color 2"), number("jumpSize", "Size", 6, 30, 2), number("jumpWidth", "Width", 1, 10, 1),
                                number("jumpTime", "Time", 10, 40, 5), toggle("jumpFill", "Fill")),
                        new Module("Block Outline", "outline", color("outlineColor", "Color"), number("outlineWidth", "Width", 1, 8, 1),
                                number("outlineAlpha", "Opacity", 20, 100, 20), toggle("outlineFill", "Fill"), number("fillAlpha", "Fill Alpha", 10, 80, 10)),
                        new Module("Crosshair", "crosshair", color("crossColor", "Color"), number("crossSize", "Size", 2, 12, 1),
                                number("crossGap", "Gap", 0, 8, 1), number("crossThickness", "Thick", 1, 4, 1), toggle("crossDot", "Dot"))
                },
                { // Render
                        new Module("Item Position", "handCustom", number("handX", "Left/Right", -20, 20, 1),
                                number("handY", "Up/Down", -20, 20, 1), number("handZ", "Near/Far", -20, 20, 1),
                                number("handScale", "Size", 50, 150, 10), number("tiltZ", "Tilt L/R", -90, 90, 5)),
                        new Module("Swing Anim", "swingAnim", mode("swingAnim", "Type", 1, HandView.ANIMS)),
                        new Module("Custom Sky", "sky", color("skyColor", "Color"), number("rainbowSpeed", "RGB Speed", 1, 6, 1)),
                        new Module("Sky Mix", "skyMix", mode("skyMixMode", "Type", 0, SkyColor.MIX_MODES), color("skyColor", "Color 1"),
                                color("skyColor2", "Color 2"), number("skyMixSpeed", "Speed", 1, 8, 1)),
                        new Module("Custom Fog", "fog", color("fogColor", "Color")),
                        new Module("FullBright", "fullBright")
                },
                { // PVP
                        new Module("Hit Particles", "fx", color("fxColor", "Color"),
                                toggle("fxPlayers", "Players"), toggle("fxMonsters", "Monsters"),
                                toggle("fxAnimals", "Animals"), toggle("fxSelf", "On me"), mode("fxShape", "Shape", 0, HitParticles.SHAPES),
                                number("fxCount", "Count", 5, 50, 5), number("fxSize", "Size", 1, 10, 1), number("fxLife", "Time", 8, 40, 4),
                                number("fxSpread", "Spread", 1, 6, 1), toggle("fxGravity", "Gravity")),
                        new Module("Target HUD", "targetHud", color("hpColor", "HP Color")),
                        new Module("Potion HUD", "potions", color("potionColor", "Color")),
                        new Module("Target Meteors", "meteor", color("meteorColor", "Color"), number("meteorCount", "Count", 1, 6, 1),
                                number("meteorSpeed", "Speed", 1, 8, 1)),
                        new Module("Target Marker", "marker", mode("markerAnim", "Anim", 0, WorldFx.MARKER_ANIMS), number("markerSpeed", "Speed", 1, 8, 1),
                                number("markerAlpha", "Alpha", 20, 100, 10), color("markerColor", "Color"), number("markerSize", "Size", 20, 80, 10))
                },
                { // HUD
                        new Module("HUD Style", null, toggle("hudGlass", "Glass"), color("hudColor", "Color"),
                                number("hudAlpha", "Alpha", 20, 100, 10), number("hudScale", "Size", 50, 150, 10)),
                        new Module("Function List", "list", color("listColor", "Color")),
                        new Module("Armor HUD", "armor"),
                        new Module("Inventory", "invColor"),
                        new Module("YOU INFO", "youInfo"),
                        new Module("Hotbar", "hotbar", color("hotbarSelect", "Select")),
                        new Module("Scoreboard", "scoreboard"),
                        new Module("Watermark", "watermark"),
                        new Module("Panel", "panel", color("panelColor", "Color"), color("panelText", "Text"),
                                color("logoColor", "Logo"), number("panelAlpha", "Opacity", 20, 100, 20), toggle("panelStats", "Stats")),
                        new Module("FPS", "fps"),
                        new Module("Coords", "coords")
                },
                { // Music
                        new Module("Play / Stop", "musicPlay", number("musicVolume", "Volume", 10, 100, 10),
                                number("musicSpeed", "Speed %", 50, 200, 10)),
                        new Module("Previous", "musicPrev"),
                        new Module("Next", "musicNext"),
                        new Module("Music HUD", "musicHud")
                },
                { // Other
                        new Module("NoRender", "noRender"),
                        new Module("Screen Format", null, mode("aspect", "Ratio", 0, Extras.ASPECTS)),
                        new Module("Take All (SP)", "takeAll"),
                        new Module("Menu Style", null, mode("theme", "Theme", 0, themes), color("accentColor", "Accent"),
                                number("menuAlpha", "Alpha", 20, 100, 10), number("menuScale", "Size", 60, 130, 10), toggle("blur", "Blur"), toggle("glass", "Glass")),
                        new Module("Color Mix", "mix", color("mixColor", "2nd Color"), number("rainbowSpeed", "Speed", 1, 6, 1)),
                        new Module("Donate", "donate", mode("donateMode", "Send to", 0, Donate.MODES)),
                        new Module("Reset HUD", "resetHud")
                }
        };
        return columns;
    }

    private static final int COLUMN = 104, GAP = 5, HEADER = 20, ROW = 16, VISIBLE = 10;
    private static final int TOTAL_WIDTH = COLUMN * 6 + GAP * 5;
    private static final int TOTAL_HEIGHT = HEADER + ROW * VISIBLE + 4;

    // Открытые настройки и прокрутка запоминаются, пока игра запущена
    private static final Set<String> expanded = new HashSet<>();
    private static final int[] scroll = new int[6];
    private int draggedBar = -1;
    private boolean movingMenu = false;
    private int grabX, grabY;

    private List<Row> rows(int column) {
        List<Row> rows = new ArrayList<>();
        for (Module module : columns()[column]) {
            rows.add(new Row(module, null));
            if (expanded.contains(module.name)) {
                for (Option option : module.options) rows.add(new Row(module, option));
            }
        }
        return rows;
    }

    private int maxScroll(int column) { return Math.max(0, rows(column).size() - VISIBLE); }

    private float scale() {
        return Math.min((this.width - 8f) / TOTAL_WIDTH, (this.height - 100f) / TOTAL_HEIGHT) >= 1
                ? Settings.get("menuScale") / 100f
                : Math.min((this.width - 8f) / TOTAL_WIDTH, (this.height - 100f) / TOTAL_HEIGHT) * Settings.get("menuScale") / 100f;
    }

    private int left() { return (int) ((this.width / scale() - TOTAL_WIDTH) / 2) + Settings.get("menuPosX"); }

    private int top() { return (int) ((this.height / scale() - TOTAL_HEIGHT) / 2) + Settings.get("menuPosY"); }

    private int columnX(int column) { return left() + column * (COLUMN + GAP); }

    private void scrollTo(int column, int my) {
        float part = (my - top() - HEADER) / (float) (ROW * VISIBLE);
        scroll[column] = Math.max(0, Math.min(maxScroll(column), Math.round(part * maxScroll(column))));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, this.width, this.height, 0x50000000);
        float scale = scale();
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);

        // Элементы HUD за пределами меню можно таскать
        boolean overMenu = mx >= left() && mx < left() + TOTAL_WIDTH && my >= top() && my < top() + TOTAL_HEIGHT;
        Hud.drag(mouseX, mouseY, overMenu || draggedBar >= 0 || movingMenu);

        int accent = Settings.color("accentColor");
        Theme theme = Theme.current();
        boolean glass = Settings.on("glass");
        int alpha = Settings.get("menuAlpha") * 255 / 100;
        int panel = ((glass ? alpha / 2 : alpha) << 24) | theme.panel;

        GlStateManager.pushMatrix();
        GlStateManager.scale(scale, scale, 1.0f);
        drawCenteredString(this.fontRenderer, "Team Visuals", left() + TOTAL_WIDTH / 2, top() - 12, accent);
        drawCenteredString(this.fontRenderer, "ЛКМ: вкл/выкл   ПКМ или >: настройки",
                left() + TOTAL_WIDTH / 2, top() + TOTAL_HEIGHT + 4, 0xAAAAAA);

        for (int c = 0; c < TABS.length; c++) {
            int x = columnX(c), y = top();
            Draw.roundRect(x, y, COLUMN, TOTAL_HEIGHT, 8, panel);
            if (glass) {
                Draw.roundRect(x + 1, y + 1, COLUMN - 2, HEADER - 4, 7, 0x28FFFFFF);
                Draw.roundRect(x + 7, y, COLUMN - 14, 1, 0.5f, 0x90FFFFFF);
            }
            text(TABS[c], x + (COLUMN - this.fontRenderer.getStringWidth(TABS[c])) / 2, y + 6, theme.text);
            Draw.roundRect(x + 10, y + HEADER - 3, COLUMN - 20, 1.5f, 0.5f, 0xFF000000 | accent);

            List<Row> rows = rows(c);
            scroll[c] = Math.min(scroll[c], maxScroll(c));
            for (int i = 0; i < VISIBLE && scroll[c] + i < rows.size(); i++) {
                drawRow(rows.get(scroll[c] + i), x + 3, y + HEADER + 2 + i * ROW, mx, my, accent, theme);
            }

            // Ползунок есть в каждой колонке
            int track = ROW * VISIBLE;
            int thumb = Math.max(20, track * VISIBLE / Math.max(VISIBLE, rows.size()));
            int thumbY = y + HEADER + (maxScroll(c) == 0 ? 0 : (track - thumb) * scroll[c] / maxScroll(c));
            Draw.roundRect(x + COLUMN - 7, y + HEADER, 4, track, 2, 0x60000000);
            Draw.roundRect(x + COLUMN - 7, thumbY, 4, thumb, 2, 0xFF000000 | accent);
        }
        GlStateManager.popMatrix();
        drawInfo();
    }

    private static final String[] INFO = {"version - 2.0", "created - krifer", "name - teamvisuals", "data - 04.12.26"};

    // Надпись в левом верхнем углу: каждая буква своего оттенка, градиент переливается
    private void drawInfo() {
        for (int line = 0; line < INFO.length; line++) {
            int x = 4;
            for (int i = 0; i < INFO[line].length(); i++) {
                String letter = "\u00a7l" + INFO[line].charAt(i);
                this.fontRenderer.drawStringWithShadow(letter, x, 4 + line * 10, Settings.wave("accentColor", i * 0.3f + line * 0.6f));
                x += this.fontRenderer.getStringWidth(letter);
            }
        }
    }

    private void drawRow(Row row, int x, int y, int mx, int my, int accent, Theme theme) {
        Option option = row.option;
        int indent = option == null ? 0 : 6;
        int width = COLUMN - 12 - indent;
        x += indent;
        boolean hovered = mx >= x && mx < x + width && my >= y && my < y + ROW - 2;
        boolean enabled = option == null
                ? row.module.key != null && !isAction(row.module) && Settings.get(row.module.key) != 0
                : option.toggle && Settings.on(option.key);

        int alpha = Settings.on("glass") ? 0x70 : 0xFF;
        int background = (alpha << 24) | (enabled ? accent : (hovered ? theme.hover : theme.row));
        int label = enabled ? (isLight(accent) ? 0x101010 : 0xFFFFFF) : theme.text;
        Draw.roundRect(x, y, width, ROW - 2, 5, background);
        text("\u00a7l" + (option == null ? row.module.name : option.label), x + 4, y + 3, label);

        if (option == null) {
            if (row.module.options.length > 0) {
                text(expanded.contains(row.module.name) ? "v" : ">", x + width - 9, y + 3, label);
            }
        } else if (option.color) {
            Draw.roundRect(x + width - 12, y + 3, 8, 8, 4, 0xFF000000 | Settings.color(option.key));
        } else if (!option.toggle) {
            int v = Settings.get(option.key);
            String value = option.names == null ? String.valueOf(v) : option.names[Math.floorMod(v, option.names.length)];
            text(value, x + width - 3 - this.fontRenderer.getStringWidth(value), y + 3, theme.text);
        }
    }

    private static boolean isAction(Module module) {
        return "donate".equals(module.key) || "resetHud".equals(module.key)
                || (module.key != null && (module.key.equals("musicPlay") || module.key.equals("musicPrev") || module.key.equals("musicNext")));
    }

    private static boolean isLight(int c) {
        return Settings.red(c) * 0.3f + Settings.green(c) * 0.59f + Settings.blue(c) * 0.11f > 0.6f;
    }

    private void text(String s, int x, int y, int color) {
        this.fontRenderer.drawString(s, x, y, color, isLight(color));
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button != 0 && button != 1) return;
        float scale = scale();
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);

        // Меню двигается за надпись "Team Visuals" сверху
        if (button == 0 && my >= top() - 16 && my < top() && Math.abs(mx - (left() + TOTAL_WIDTH / 2)) < 60) {
            movingMenu = true;
            grabX = mx - Settings.get("menuPosX");
            grabY = my - Settings.get("menuPosY");
            return;
        }

        for (int c = 0; c < TABS.length; c++) {
            int x = columnX(c);
            int listTop = top() + HEADER;
            if (mx < x || mx >= x + COLUMN || my < listTop || my >= listTop + ROW * VISIBLE) continue;

            if (mx >= x + COLUMN - 9) { // ползунок
                draggedBar = c;
                scrollTo(c, my);
                return;
            }
            int index = scroll[c] + (my - listTop - 2) / ROW;
            List<Row> rows = rows(c);
            if (index < 0 || index >= rows.size()) return;
            Row row = rows.get(index);

            if (row.option != null) {
                row.option.change(button == 0 ? 1 : -1);
                if (row.option.key.equals("musicVolume") || row.option.key.equals("musicSpeed")) Music.apply();
                if (row.option.key.equals("blur")) updateBlur();
                return;
            }
            Module module = row.module;
            boolean arrow = mx >= x + COLUMN - 24; // стрелка справа - для телефона без ПКМ
            if (button == 1 || (arrow && module.options.length > 0) || module.key == null) {
                if (module.options.length > 0 && !expanded.remove(module.name)) expanded.add(module.name);
            } else if (module.key.equals("donate")) {
                this.mc.displayGuiScreen(null);
                Donate.send();
            } else if (module.key.equals("musicPlay")) {
                if (Music.playing()) Music.stop(); else Music.play();
            } else if (module.key.equals("musicPrev")) {
                Music.skip(-1);
            } else if (module.key.equals("musicNext")) {
                Music.skip(1);
            } else if (module.key.equals("resetHud")) {
                Settings.resetPositions();
                Settings.set("menuPosX", 0);
                Settings.set("menuPosY", 0);
            } else {
                Settings.set(module.key, Settings.get(module.key) == 0 ? 1 : 0);
            }
            return;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (movingMenu) {
            Settings.set("menuPosX", (int) (mouseX / scale()) - grabX);
            Settings.set("menuPosY", (int) (mouseY / scale()) - grabY);
        }
        if (draggedBar >= 0) scrollTo(draggedBar, (int) (mouseY / scale()));
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        draggedBar = -1;
        movingMenu = false;
    }

    // Колесо мыши прокручивает колонку под курсором
    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int mx = (int) (Mouse.getEventX() * this.width / this.mc.displayWidth / scale());
        for (int c = 0; c < TABS.length; c++) {
            if (mx >= columnX(c) && mx < columnX(c) + COLUMN) {
                scroll[c] = Math.max(0, Math.min(maxScroll(c), scroll[c] + (wheel < 0 ? 1 : -1)));
            }
        }
    }

    // Размытие мира за меню (стандартный шейдер Minecraft)
    private void updateBlur() {
        if (!OpenGlHelper.shadersSupported || this.mc.world == null) return;
        if (Settings.on("blur")) {
            this.mc.entityRenderer.loadShader(new ResourceLocation("shaders/post/blur.json"));
        } else {
            this.mc.entityRenderer.stopUseShader();
        }
    }

    @Override
    public void initGui() {
        updateBlur();
    }

    @Override
    public void onGuiClosed() {
        if (Settings.on("blur")) this.mc.entityRenderer.stopUseShader();
        Settings.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
