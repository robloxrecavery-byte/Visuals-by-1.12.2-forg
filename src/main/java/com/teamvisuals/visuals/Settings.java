package com.teamvisuals.visuals;

import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
    public static final List<String> friends = new ArrayList<>();
    private static final String[] HUD_IDS = {"target", "you", "potions", "mark", "panel", "score", "fps", "coords", "stats", "hotbar"};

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
        VALUES.put("tiltX", 0);
        VALUES.put("tiltY", 0);
        VALUES.put("tiltZ", 0);
        VALUES.put("hat", 0);
        VALUES.put("hatStyle", 0);
        VALUES.put("hatColor", 4);
        VALUES.put("hatSize", 60);
        VALUES.put("fx", 0);
        VALUES.put("fxColor", 5);
        VALUES.put("fxPlayers", 1);
        VALUES.put("fxMonsters", 1);
        VALUES.put("fxAnimals", 1);
        VALUES.put("fxSelf", 0);
        VALUES.put("fxSpread", 2);
        VALUES.put("fxGravity", 1);
        VALUES.put("fxShape", 0);
        VALUES.put("fxCount", 20);
        VALUES.put("fxSize", 4);
        VALUES.put("fxLife", 16);
        VALUES.put("glint", 0);
        VALUES.put("glintColor", 5);
        VALUES.put("glintPower", 80);
        VALUES.put("potions", 0);
        VALUES.put("potionColor", 5);
        VALUES.put("hotbar", 0);
        VALUES.put("hotbarColor", 9);
        VALUES.put("hotbarSelect", 6);
        VALUES.put("scoreboard", 0);
        VALUES.put("hudGlass", 1);
        VALUES.put("hudColor", 9);
        for (String id : HUD_IDS) {
            VALUES.put(id + "PosX", -1); // -1 = место по умолчанию
            VALUES.put(id + "PosY", -1);
        }
    }

    public static void load(File file) {
        config = new Configuration(file);
        config.load();
        friends.clear();
        friends.addAll(Arrays.asList(config.get("friends", "list", new String[0]).getStringList()));
        for (Map.Entry<String, Integer> e : VALUES.entrySet()) {
            e.setValue(config.get("visuals", e.getKey(), e.getValue()).getInt());
        }
        save();
    }

    public static void save() {
        for (Map.Entry<String, Integer> e : VALUES.entrySet()) {
            config.get("visuals", e.getKey(), e.getValue()).set(e.getValue());
        }
        config.get("friends", "list", new String[0]).set(friends.toArray(new String[0]));
        config.save();
    }

    public static void resetPositions() {
        for (String id : HUD_IDS) {
            set(id + "PosX", -1);
            set(id + "PosY", -1);
        }
        save();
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
