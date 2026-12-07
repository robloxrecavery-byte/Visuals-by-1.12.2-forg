package com.teamvisuals;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Все настройки: число по имени. Переключатели 0/1. Хранятся в config/teamvisuals.json */
public final class Config {
    public static final String[] COLOR_NAMES = {"White", "Red", "Orange", "Yellow", "Green", "Turquoise", "Blue", "Purple", "Pink", "Black",
            "Lime", "Mint", "Sky", "Navy", "Indigo", "Violet", "Magenta", "Rose", "Coral", "Gold", "Brown", "Silver", "Gray", "Crimson",
            "Salmon", "Peach", "Lemon", "Emerald", "Teal", "Cyan", "Azure", "Lavender", "Plum", "Rainbow"};
    private static final int[] COLORS = {0xFFFFFF, 0xFF3333, 0xFF8800, 0xFFFF00, 0x33FF33, 0x00FFCC, 0x0099FF, 0x8800FF, 0xFF3399, 0x000000,
            0xAAFF00, 0x88FFC0, 0x66CCFF, 0x1A2A88, 0x5544DD, 0xBB66FF, 0xFF00FF, 0xFF6688, 0xFF7755, 0xFFC400, 0x8B5A2B, 0xC0C0C8, 0x707078,
            0xDC143C, 0xFA8072, 0xFFCBA4, 0xFFF44F, 0x10B981, 0x008080, 0x00FFFF, 0x3388FF, 0xB9A6FF, 0x8E4585};

    private static final Map<String, Integer> VALUES = new LinkedHashMap<>();
    public static final List<String> FRIENDS = new ArrayList<>();

    static {
        String defaults = "hatStyle:0 wingsStyle:2 jumpWidth:4 jumpFill:0 outlineAlpha:100 outlineFill:0 fillAlpha:30 "
                + "trailLength:20 trailAlpha:60 fxShape:0 fxLife:16 fxGravity:1 katana:0 katanaStyle:0 glint:0 glintColor:5 glintPower:80 glintStatic:0 "
                + "packState:0 distortion:-1 hat:0 hatColor:4 hatSize:60 wings:0 wingsColor:7 wingsSize:60 walk:0 walkType:0 walkColor:0 walkSize:5 walkCount:1 "
                + "trail:0 trailStyle:0 trailMode:1 trailColor:6 trailColor2:8 trailHeight:40 "
                + "jump:0 jumpMode:1 jumpColor:6 jumpColor2:8 jumpSize:12 jumpTime:15 "
                + "outline:0 outlineColor:5 outlineWidth:3 crosshair:0 crossColor:5 crossSize:5 crossGap:2 crossThickness:1 crossDot:0 "
                + "handCustom:0 handX:0 handY:0 handZ:0 handScale:100 tiltZ:0 swingAnim:0 sky:0 skyColor:7 skyMix:0 skyMixMode:0 skyColor2:8 skyMixSpeed:2 "
                + "fog:0 fogColor:7 fullBright:0 "
                + "fx:0 fxColor:5 fxPlayers:1 fxMonsters:1 fxAnimals:1 fxSelf:0 fxCount:20 fxSize:4 fxSpread:2 "
                + "targetHud:0 hpColor:4 potions:0 potionColor:5 meteor:0 meteorColor:7 meteorCount:3 meteorSpeed:3 "
                + "marker:0 markerAnim:0 markerSpeed:3 markerAlpha:100 markerColor:8 markerSize:40 "
                + "hudGlass:1 hudColor:9 hudAlpha:60 hudScale:100 list:0 listColor:6 armor:0 invColor:0 youInfo:0 hotbar:0 hotbarSelect:6 "
                + "scoreboard:0 watermark:1 panel:0 panelColor:1 panelText:0 logoColor:0 panelAlpha:60 panelStats:1 fps:0 coords:0 "
                + "musicVolume:60 musicSpeed:100 musicHud:0 track:0 noRender:0 aspect:0 takeAll:0 "
                + "theme:0 accentColor:6 menuAlpha:90 menuScale:100 menuPosX:0 menuPosY:0 blur:0 glass:0 mix:0 mixColor:8 rainbowSpeed:2 donateMode:0";
        for (String pair : defaults.split(" ")) {
            String[] kv = pair.split(":");
            VALUES.put(kv[0], Integer.parseInt(kv[1]));
        }
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("teamvisuals.json"); }

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            JsonObject json = new Gson().fromJson(Files.readString(file(), StandardCharsets.UTF_8), JsonObject.class);
            for (String key : json.keySet()) {
                if (key.equals("friends")) json.getAsJsonArray(key).forEach(e -> FRIENDS.add(e.getAsString()));
                else VALUES.put(key, json.get(key).getAsInt());
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("[TeamVisuals] config error: " + e);
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        VALUES.forEach(json::addProperty);
        json.add("friends", new Gson().toJsonTree(FRIENDS));
        try {
            Files.writeString(file(), new Gson().toJson(json), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("[TeamVisuals] config error: " + e);
        }
    }

    public static int get(String key) { return VALUES.getOrDefault(key, 0); }

    public static boolean on(String key) { return get(key) == 1; }

    public static void set(String key, int value) { VALUES.put(key, value); }

    public static void resetPositions() {
        VALUES.keySet().removeIf(k -> k.endsWith("PosX") || k.endsWith("PosY"));
        set("menuPosX", 0);
        set("menuPosY", 0);
    }

    private static int pick(String key) {
        int i = Math.floorMod(get(key), COLOR_NAMES.length);
        if (i < COLORS.length) return COLORS[i];
        long period = 12000L / Math.max(1, get("rainbowSpeed"));
        return hue((System.currentTimeMillis() % period) / (float) period);
    }

    public static int hue(float h) { return Mth.hsvToRgb(h - (float) Math.floor(h), 1.0f, 1.0f) & 0xFFFFFF; }

    public static int lerp(int a, int b, double t) {
        int result = 0;
        for (int s = 0; s <= 16; s += 8) {
            int x = (a >> s) & 0xFF, y = (b >> s) & 0xFF;
            result |= (int) (x + (y - x) * t) << s;
        }
        return result;
    }

    private static double time() { return (System.currentTimeMillis() % 100000L) / 1000.0; }

    /** Цвет 0xRRGGBB с учётом Color Mix */
    public static int color(String key) {
        int first = pick(key);
        if (!on("mix") || key.equals("mixColor")) return first;
        return lerp(first, pick("mixColor"), (Math.sin(time() * get("rainbowSpeed")) + 1) / 2);
    }

    public static int argb(String key) { return 0xFF000000 | color(key); }

    public static int wave(String key, double shift) {
        return 0xFF000000 | lerp(pick(key), pick("mixColor"), (Math.sin(time() * 2 + shift) + 1) / 2);
    }

    /** mode: 0 один цвет, 1 градиент, 2 радуга */
    public static int shade(int mode, String first, String second, double phase) {
        if (mode == 2) return hue((float) (phase + time() * 0.15 * get("rainbowSpeed")));
        if (mode == 0) return color(first);
        return lerp(color(first), color(second), (Math.sin(phase * Math.PI * 2 + time() * 2) + 1) / 2);
    }
}
