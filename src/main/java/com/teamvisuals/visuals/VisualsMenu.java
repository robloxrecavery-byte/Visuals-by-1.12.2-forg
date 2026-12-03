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

    private static final String[] TABS = {"Visuals", "Render", "HUD", "Other"};

    private static Module[][] columns;

    private static Module[][] columns() {
        if (columns != null) return columns;
        String[] themes = new String[Theme.ALL.length];
        for (int i = 0; i < themes.length; i++) themes[i] = Theme.ALL[i].name;

        columns = new Module[][]{
                { // Visuals
                        new Module("Cone Hat", "hat", mode("hatStyle", "Style", 0, ConeHat.STYLES),
                                color("hatColor", "Color"), number("hatSize", "Size", 40, 90, 5)),
                        new Module("Hit Particles", "fx", color("fxColor", "Color"),
                                toggle("fxPlayers", "Players"), toggle("fxMonsters", "Monsters"),
                                toggle("fxAnimals", "Animals"), toggle("fxSelf", "On me"), mode("fxShape", "Shape", 0, HitParticles.SHAPES),
                                number("fxCount", "Count", 5, 50, 5), number("fxSize", "Size", 1, 10, 1), number("fxLife", "Time", 8, 40, 4),
                                number("fxSpread", "Spread", 1, 6, 1), toggle("fxGravity", "Gravity")),
                        new Module("Enchant Color", "glint", color("glintColor", "Color"), number("glintPower", "Power", 20, 100, 20)),
                        new Module("Block Outline", "outline", color("outlineColor", "Color"), number("outlineWidth", "Width", 1, 8, 1),
                                number("outlineAlpha", "Opacity", 20, 100, 20), toggle("outlineFill", "Fill"), number("fillAlpha", "Fill Alpha", 10, 80, 10)),
                        new Module("Crosshair", "crosshair", color("crossColor", "Color"), number("crossSize", "Size", 2, 12, 1),
                                number("crossGap", "Gap", 0, 8, 1), number("crossThickness", "Thick", 1, 4, 1), toggle("crossDot", "Dot"))
                },
                { // Render
                        new Module("Item Position", "handCustom", number("handX", "Left/Right", -20, 20, 1),
                                number("handY", "Up/Down", -20, 20, 1), number("handZ", "Near/Far", -20, 20, 1),
                                number("handScale", "Size", 50, 150, 10), number("tiltZ", "Tilt L/R", -90, 90, 5),
                                number("tiltX", "Tilt X", -90, 90, 5), number("tiltY", "Turn", -90, 90, 5)),
                        new Module("Photo Preset", "preset"),
                        new Module("Swing Anim", "swingAnim", mode("swingAnim", "Type", 1, HandView.ANIMS)),
                        new Module("Custom Sky", "sky", color("skyColor", "Color"), number("rainbowSpeed", "RGB Speed", 1, 6, 1)),
                        new Module("Custom Fog", "fog", color("fogColor", "Color")),
                        new Module("FullBright", "fullBright")
                },
                { // HUD
                        new Module("HUD Style", null, toggle("hudGlass", "Glass"), color("hudColor", "Color")),
                        new Module("YOU INFO", "youInfo"),
                        new Module("Target HUD", "targetHud", color("hpColor", "HP Color")),
                        new Module("Potion HUD", "potions", color("potionColor", "Color")),
                        new Module("Hotbar", "hotbar", color("hotbarColor", "Color"), color("hotbarSelect", "Select")),
                        new Module("Scoreboard", "scoreboard"),
                        new Module("Watermark", "watermark"),
                        new Module("Panel", "panel", color("panelColor", "Color"), color("panelText", "Text"),
                                color("logoColor", "Logo"), number("panelAlpha", "Opacity", 20, 100, 20), toggle("panelStats", "Stats")),
                        new Module("FPS", "fps"),
                        new Module("Coords", "coords")
                },
                { // Other
                        new Module("Menu Style", null, mode("theme", "Theme", 0, themes), color("accentColor", "Accent"),
                                number("menuAlpha", "Alpha", 20, 100, 10), toggle("blur", "Blur"), toggle("glass", "Glass")),
                        new Module("Donate", "donate", mode("donateMode", "Send to", 0, Donate.MODES)),
                        new Module("Reset HUD", "resetHud")
                }
        };
        return columns;
    }

    private static final int COLUMN = 104, GAP = 5, HEADER = 20, ROW = 16, VISIBLE = 10;
    private static final int TOTAL_WIDTH = COLUMN * 4 + GAP * 3;
    private static final int TOTAL_HEIGHT = HEADER + ROW * VISIBLE + 4;

    // Открытые настройки и прокрутка запоминаются, пока игра запущена
    private static final Set<String> expanded = new HashSet<>();
    private static final int[] scroll = new int[4];
    private int draggedBar = -1;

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
        return Math.min(1.0f, Math.min((this.width - 8f) / TOTAL_WIDTH, (this.height - 36f) / TOTAL_HEIGHT));
    }

    private int left() { return (int) ((this.width / scale() - TOTAL_WIDTH) / 2); }

    private int top() { return (int) ((this.height / scale() - TOTAL_HEIGHT) / 2); }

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
        Hud.drag(mouseX, mouseY, overMenu || draggedBar >= 0);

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
        text(option == null ? row.module.name : option.label, x + 4, y + 3, label);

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
        return "donate".equals(module.key) || "resetHud".equals(module.key) || "preset".equals(module.key);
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
            } else if (module.key.equals("preset")) {
                // Меч крупный, почти лежит и смотрит остриём влево
                Settings.set("handCustom", 1);
                Settings.set("handX", 0);
                Settings.set("handY", 3);
                Settings.set("handZ", 0);
                Settings.set("handScale", 130);
                Settings.set("tiltX", -90);
                Settings.set("tiltY", 0);
                Settings.set("tiltZ", 75);
            } else if (module.key.equals("resetHud")) {
                Settings.resetPositions();
            } else {
                Settings.set(module.key, Settings.get(module.key) == 0 ? 1 : 0);
            }
            return;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (draggedBar >= 0) scrollTo(draggedBar, (int) (mouseY / scale()));
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        draggedBar = -1;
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
