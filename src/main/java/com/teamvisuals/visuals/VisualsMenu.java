package com.teamvisuals.visuals;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Mouse;

import java.io.IOException;

public class VisualsMenu extends GuiScreen {

    private static final String[] TABS = {"Block", "Crosshair", "Render", "HUD", "Panel", "More"};

    // Одна настройка = одна строка; нажатие переключает значение по кругу
    private static class Option {
        final String key, label;
        final int min, max, step;
        final char type; // 't' - вкл/выкл, 'c' - цвет, 'n' - число, 'm' - режим, 'a' - действие

        Option(String key, String label, char type, int min, int max, int step) {
            this.key = key; this.label = label; this.type = type;
            this.min = min; this.max = max; this.step = step;
        }

        // direction: 1 - вперёд (левая кнопка), -1 - назад (правая)
        void change(int direction) {
            int v = Settings.get(key) + step * direction;
            if (v > max) v = min;
            if (v < min) v = max;
            Settings.set(key, v);
        }
    }

    private static Option toggle(String key, String label) { return new Option(key, label, 't', 0, 1, 1); }
    private static Option color(String key, String label) { return new Option(key, label, 'c', 0, Settings.COLOR_NAMES.length - 1, 1); }
    private static Option number(String key, String label, int min, int max, int step) { return new Option(key, label, 'n', min, max, step); }

    private static final Option[][] OPTIONS = {
            { toggle("outline", "Outline"), color("outlineColor", "Color"), number("outlineWidth", "Width", 1, 8, 1),
              number("outlineAlpha", "Opacity", 20, 100, 20), toggle("outlineFill", "Fill"), number("fillAlpha", "Fill Alpha", 10, 80, 10) },
            { toggle("crosshair", "Custom"), color("crossColor", "Color"), number("crossSize", "Size", 2, 12, 1),
              number("crossGap", "Gap", 0, 8, 1), number("crossThickness", "Thickness", 1, 4, 1), toggle("crossDot", "Dot") },
            { toggle("sky", "Custom Sky"), color("skyColor", "Sky Color"), toggle("fog", "Custom Fog"),
              color("fogColor", "Fog Color"), number("rainbowSpeed", "RGB Speed", 1, 6, 1), toggle("fullBright", "FullBright"),
              toggle("handCustom", "Custom Hand"), toggle("swingAnim", "Swipe Anim"), number("handX", "Hand X", -20, 20, 1),
              number("handY", "Hand Y", -20, 20, 1), number("handZ", "Hand Z", -20, 20, 1), number("handScale", "Size", 50, 150, 10) },
            { toggle("youInfo", "YOU INFO"), toggle("targetHud", "Target HUD"), color("hpColor", "HP Color"),
              number("hudX", "Target X", 10, 210, 20), number("hudY", "Target Y", 0, 150, 10), toggle("watermark", "Watermark"),
              toggle("fps", "FPS"), toggle("coords", "Coords"),
              new Option("donateMode", "Send to", 'm', 0, Donate.MODES.length - 1, 1), new Option("donate", "Donate", 'a', 0, 0, 0) },
            { toggle("panel", "Panel"), color("panelColor", "Color"), color("panelText", "Text"),
              color("logoColor", "Logo"), number("panelAlpha", "Opacity", 20, 100, 20), toggle("panelStats", "Stats") },
            { new Option("theme", "Theme", 'm', 0, Theme.ALL.length - 1, 1), color("accentColor", "Accent"),
              number("menuAlpha", "Alpha", 20, 100, 10),
              toggle("blur", "Blur"), toggle("glass", "Liquid Glass") }
    };

    private static final int COLUMN = 80, GAP = 5, HEADER = 20, ROW = 17;
    private static final int TOTAL_WIDTH = COLUMN * 6 + GAP * 5 + 10; // 10 - место под ползунок
    private static final int TOTAL_HEIGHT = HEADER + ROW * 8 + 4;
    private static final int VISIBLE = 8; // сколько строк видно сразу

    private int scroll = 0;
    private boolean dragging = false;

    private int maxScroll() {
        int longest = 0;
        for (Option[] column : OPTIONS) longest = Math.max(longest, column.length);
        return Math.max(0, longest - VISIBLE);
    }

    // Первая видимая строка колонки (короткие колонки не уезжают целиком)
    private int first(int column) {
        return Math.min(scroll, Math.max(0, OPTIONS[column].length - VISIBLE));
    }

    private int rows(int column) { return Math.min(VISIBLE, OPTIONS[column].length); }

    private int barX() { return left() + TOTAL_WIDTH - 6; }

    private void scrollTo(int my) {
        float part = (my - top()) / (float) TOTAL_HEIGHT;
        scroll = Math.max(0, Math.min(maxScroll(), Math.round(part * maxScroll())));
    }

    // Меню уменьшается, если экран слишком узкий или низкий
    private float scale() {
        return Math.min(1.0f, Math.min((this.width - 8f) / TOTAL_WIDTH, (this.height - 30f) / TOTAL_HEIGHT));
    }

    private int left() { return (int) ((this.width / scale() - TOTAL_WIDTH) / 2); }

    private int top() { return (int) ((this.height / scale() - TOTAL_HEIGHT) / 2); }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, this.width, this.height, 0x60000000);
        float scale = scale();
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);
        int accent = Settings.color("accentColor");
        Theme theme = Theme.current();
        boolean glass = Settings.on("glass");
        int alpha = Settings.get("menuAlpha") * 255 / 100;
        int panelColor = ((glass ? alpha / 2 : alpha) << 24) | theme.panel;

        GlStateManager.pushMatrix();
        GlStateManager.scale(scale, scale, 1.0f);
        drawCenteredString(this.fontRenderer, "Team Visuals", left() + TOTAL_WIDTH / 2, top() - 12, accent);

        for (int c = 0; c < TABS.length; c++) {
            int x = left() + c * (COLUMN + GAP);
            int y = top();
            Draw.roundRect(x, y, COLUMN, HEADER + ROW * rows(c) + 4, 8, panelColor);
            if (glass) {
                // Блики стекла: светлый верх и тонкая полоска по краю
                Draw.roundRect(x + 1, y + 1, COLUMN - 2, HEADER - 4, 7, 0x28FFFFFF);
                Draw.roundRect(x + 7, y, COLUMN - 14, 1, 0.5f, 0x90FFFFFF);
            }
            text(TABS[c], x + (COLUMN - this.fontRenderer.getStringWidth(TABS[c])) / 2, y + 6, theme.text);
            Draw.roundRect(x + 10, y + HEADER - 3, COLUMN - 20, 1.5f, 0.5f, 0xFF000000 | accent);

            for (int i = 0; i < rows(c); i++) {
                drawOption(OPTIONS[c][first(c) + i], x + 3, y + HEADER + 2 + i * ROW, mx, my, accent);
            }
        }

        // Ползунок
        if (maxScroll() > 0) {
            int thumb = 30;
            int thumbY = top() + (TOTAL_HEIGHT - thumb) * scroll / maxScroll();
            Draw.roundRect(barX(), top(), 6, TOTAL_HEIGHT, 3, panelColor);
            Draw.roundRect(barX(), thumbY, 6, thumb, 3, 0xFF000000 | accent);
        }
        GlStateManager.popMatrix();
    }

    private void drawOption(Option option, int x, int y, int mx, int my, int accent) {
        int width = COLUMN - 6;
        boolean hovered = mx >= x && mx < x + width && my >= y && my < y + ROW - 2;
        boolean enabled = option.type == 't' && Settings.on(option.key);

        Theme theme = Theme.current();
        int alpha = Settings.on("glass") ? 0x70 : 0xFF;
        int background = (alpha << 24) | (enabled ? accent : (hovered ? theme.hover : theme.row));
        // На светлом цвете включённой кнопки пишем тёмным, на тёмном - белым
        int labelColor = enabled ? (isLight(accent) ? 0x101010 : 0xFFFFFF) : theme.text;
        Draw.roundRect(x, y, width, ROW - 2, 5, background);
        if (Settings.on("glass")) Draw.roundRect(x + 4, y, width - 8, 1, 0.5f, 0x50FFFFFF);
        text(option.label, x + 4, y + 4, labelColor);

        if (option.type == 'c') {
            Draw.roundRect(x + width - 13, y + 3, 9, 9, 4.5f, 0xFF000000 | Settings.color(option.key));
        } else if (option.type == 'n' || option.type == 'm') {
            String value = String.valueOf(Settings.get(option.key));
            if (option.key.equals("donateMode")) value = Donate.MODES[Settings.get(option.key)];
            if (option.key.equals("theme")) value = theme.name;
            text(value, x + width - 4 - this.fontRenderer.getStringWidth(value), y + 4, theme.text);
        }
    }

    private static boolean isLight(int c) {
        return Settings.red(c) * 0.3f + Settings.green(c) * 0.59f + Settings.blue(c) * 0.11f > 0.6f;
    }

    // Тень только у светлого текста, иначе на светлой теме он расплывается
    private void text(String s, int x, int y, int color) {
        this.fontRenderer.drawString(s, x, y, color, isLight(color));
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton != 0 && mouseButton != 1) return;
        float scale = scale();
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);

        // Нажатие на ползунок (зона шире, чтобы попадать пальцем)
        if (mouseButton == 0 && maxScroll() > 0 && mx >= barX() - 4 && mx <= barX() + 10
                && my >= top() && my <= top() + TOTAL_HEIGHT) {
            dragging = true;
            scrollTo(my);
            return;
        }

        for (int c = 0; c < TABS.length; c++) {
            int x = left() + c * (COLUMN + GAP) + 3;
            for (int i = 0; i < rows(c); i++) {
                int y = top() + HEADER + 2 + i * ROW;
                if (mx >= x && mx < x + COLUMN - 6 && my >= y && my < y + ROW - 2) {
                    Option option = OPTIONS[c][first(c) + i];
                    if (option.type == 'a') {
                        this.mc.displayGuiScreen(null); // закрываем меню, чтобы видеть чат
                        Donate.send();
                    } else {
                        option.change(mouseButton == 0 ? 1 : -1);
                        if (option.key.equals("blur")) updateBlur();
                        // Новая тема сразу ставит подходящий цвет акцента
                        if (option.key.equals("theme")) Settings.set("accentColor", Theme.current().accent);
                    }
                    return;
                }
            }
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (dragging) scrollTo((int) (mouseY / scale()));
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = false;
    }

    // Колесо мыши тоже прокручивает
    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) scroll = Math.max(0, Math.min(maxScroll(), scroll + (wheel < 0 ? 1 : -1)));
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
