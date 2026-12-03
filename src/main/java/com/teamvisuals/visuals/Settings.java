package com.teamvisuals.visuals;

import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

public class Settings {
    public static final String[] COLOR_NAMES = {"White", "Red", "Orange", "Yellow", "Green", "Turquoise", "Blue", "Purple", "Pink", "Black",
            "Lime", "Mint", "Sky", "Navy", "Indigo", "Violet", "Magenta", "Rose", "Coral", "Gold", "Brown", "Silver", "Gray", "Rainbow"};
    private static final int[] COLORS = {0xFFFFFF, 0xFF3333, 0xFF8800, 0xFFFF00, 0x33FF33, 0x00FFCC, 0x0099FF, 0x8800FF, 0xFF3399, 0x000000,
            0xAAFF00, 0x88FFC0, 0x66CCFF, 0x1A2A88, 0x5544DD, 0xBB66FF, 0xFF00FF, 0xFF6688, 0xFF7755, 0xFFC400, 0x8B5A2B, 0xC0C0C8, 0x707078};

    // Все числовые настройки: имя -> значение. Переключатели: 0 = выкл, 1 = вкл
    private static final Map<String, Integer> VALUES = new LinkedHashMap<>();
    private static Configuration config;

    static {
        VALUES.put("outline", 1);
        VALUES.put("outlineColor", 5);
        VALUES.put("outlineWidth", 3);
        VALUES.put("outlineAlpha", 100);
        VALUES.put("outlineFill", 0);
        VALUES.put("fillAlpha", 30);

        VALUES.put("crosshair", 0);
        VALUES.put("crossColor", 5);
        VALUES.put("crossSize", 5);
        VALUES.put("crossGap", 2);
        VALUES.put("crossThickness", 1);
        VALUES.put("crossDot", 0);

        VALUES.put("sky", 0);
        VALUES.put("skyColor", 7);
        VALUES.put("fog", 0);
        VALUES.put("fogColor", 7);
        VALUES.put("rainbowSpeed", 2);
        VALUES.put("fullBright", 0);

        VALUES.put("targetHud", 0);
        VALUES.put("hudX", 10);
        VALUES.put("hudY", 60);
        VALUES.put("watermark", 1);
        VALUES.put("fps", 0);
        VALUES.put("coords", 0);
        VALUES.put("youInfo", 0);
        VALUES.put("hpColor", 4);
        VALUES.put("accentColor", 6);
        VALUES.put("panel", 0);
        VALUES.put("panelColor", 1);
        VALUES.put("panelText", 0);
        VALUES.put("logoColor", 0);
        VALUES.put("panelAlpha", 60);
        VALUES.put("panelStats", 1);
        VALUES.put("handCustom", 0);
        VALUES.put("swingAnim", 0);
        VALUES.put("handX", 0);
        VALUES.put("handY", 0);
        VALUES.put("handZ", 0);
        VALUES.put("handScale", 100);
        VALUES.put("background", 0);
        VALUES.put("donateMode", 0);
        VALUES.put("theme", 0);
        VALUES.put("menuAlpha", 90);
        VALUES.put("blur", 0);
        VALUES.put("glass", 0);
    }

    public static void load(File file) {
        config = new Configuration(file);
        config.load();
        for (Map.Entry<String, Integer> e : VALUES.entrySet()) {
            e.setValue(config.get("visuals", e.getKey(), e.getValue()).getInt());
        }
        save();
    }

    public static void save() {
        for (Map.Entry<String, Integer> e : VALUES.entrySet()) {
            config.get("visuals", e.getKey(), e.getValue()).set(e.getValue());
        }
        config.save();
    }

    public static int get(String key) { return VALUES.get(key); }

    public static boolean on(String key) { return get(key) == 1; }

    public static void set(String key, int value) { VALUES.put(key, value); }

    /** Цвет в формате 0xRRGGBB. key - имя настройки с номером цвета. */
    public static int color(String key) {
        int index = Math.floorMod(get(key), COLOR_NAMES.length);
        if (index < COLORS.length) return COLORS[index];
        long period = 12000L / Math.max(1, get("rainbowSpeed"));
        float hue = (System.currentTimeMillis() % period) / (float) period;
        return MathHelper.hsvToRGB(hue, 1.0f, 1.0f);
    }

    public static float red(int c) { return ((c >> 16) & 0xFF) / 255f; }
    public static float green(int c) { return ((c >> 8) & 0xFF) / 255f; }
    public static float blue(int c) { return (c & 0xFF) / 255f; }
}
