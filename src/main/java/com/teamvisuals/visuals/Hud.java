package com.teamvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.Scoreboard;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Все элементы HUD, их масштаб и перетаскивание. */
public final class Hud {

    private static final Map<String, int[]> BOXES = new LinkedHashMap<>(); // x, y, w, h
    private static String dragged;
    private static int offsetX, offsetY, pressX, pressY;
    private static boolean wasDown;

    private static Minecraft mc() { return Minecraft.getInstance(); }

    private static boolean editing() {
        return mc().screen instanceof net.minecraft.client.gui.screens.ChatScreen || mc().screen instanceof MenuScreen;
    }

    /** Начало элемента: возвращает {x, y}; после рисования вызвать end() */
    private static int[] place(GuiGraphics g, String id, int defX, int defY, int w, int h) {
        float scale = Config.get("hudScale") / 100f;
        int sw = g.guiWidth(), sh = g.guiHeight();
        int x = Config.get(id + "PosX"), y = Config.get(id + "PosY");
        if (x == 0 && y == 0) {
            x = defX;
            y = defY;
        }
        x = Math.max(0, Math.min(x, sw - (int) (w * scale)));
        y = Math.max(0, Math.min(y, sh - (int) (h * scale)));
        BOXES.put(id, new int[]{x, y, (int) (w * scale), (int) (h * scale)});
        g.pose().pushMatrix();
        g.pose().translate(x * (1 - scale), y * (1 - scale));
        g.pose().scale(scale, scale);
        return new int[]{x, y};
    }

    private static void end(GuiGraphics g) { g.pose().popMatrix(); }

    /** Перетаскивание ЛКМ при открытом чате или меню */
    public static void drag(int mx, int my, boolean blocked) {
        boolean down = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !wasDown && !blocked) {
            for (Map.Entry<String, int[]> e : BOXES.entrySet()) {
                int[] b = e.getValue();
                if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) {
                    dragged = e.getKey();
                    offsetX = mx - b[0];
                    offsetY = my - b[1];
                    pressX = mx;
                    pressY = my;
                }
            }
        }
        if (down && dragged != null && (Math.abs(mx - pressX) > 2 || Math.abs(my - pressY) > 2)) {
            Config.set(dragged + "PosX", Math.max(1, mx - offsetX));
            Config.set(dragged + "PosY", Math.max(1, my - offsetY));
        }
        if (!down && dragged != null) {
            int[] b = BOXES.get(dragged);
            if (dragged.equals("music") && b != null && Math.abs(mx - pressX) < 3 && Math.abs(my - pressY) < 3) {
                int part = (pressX - b[0]) * 3 / Math.max(1, b[2]);
                if (part <= 0) Music.skip(-1);
                else if (part >= 2) Music.skip(1);
                else Music.toggle();
            }
            dragged = null;
            Config.save();
        }
        wasDown = down;
    }

    public static void render(GuiGraphics g, float partial) {
        LocalPlayer p = mc().player;
        if (p == null || mc().level == null || mc().options.hideGui) return;
        BOXES.keySet().retainAll(List.of("hotbar"));
        int sw = g.guiWidth(), sh = g.guiHeight();

        if (Config.on("noRender") && p.isOnFire()) {
            long t = System.currentTimeMillis() / 80;
            for (int x = 0; x < sw; x += 8) {
                int h = 8 + (int) Math.abs(Math.sin(x * 0.7 + t) * 12);
                g.fillGradient(x, sh - h, x + 7, sh, 0x00FFC400, 0xB0FF6600);
            }
        }

        if (Config.on("targetHud")) {
            Entity e = mc().crosshairPickEntity;
            Player target = e instanceof Player other ? other : (editing() ? p : null);
            if (target != null) targetHud(g, target);
        }
        if (Config.on("youInfo")) youInfo(g);
        if (Config.on("potions")) potions(g);
        if (Config.on("list")) list(g);
        if (Config.on("armor")) armor(g);
        if (Config.on("scoreboard")) scoreboard(g);
        if (Config.on("watermark")) watermark(g);
        if (Config.on("panel")) panelList(g);
        if (Config.on("musicHud") && (Music.playing() || editing())) music(g);
        if (Config.on("fps")) pill(g, "fps", "FPS: " + mc().getFps(), 5, sh - 40);
        if (Config.on("coords")) {
            pill(g, "coords", String.format("XYZ: %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ()), 5, sh - 20);
        }
    }

    private static void pill(GuiGraphics g, String id, String text, int x, int y) {
        int w = mc().font.width(text) + 12;
        int[] pos = place(g, id, x, y, w, 15);
        Draw.panel(g, pos[0], pos[1], w, 15);
        Draw.text(g, text, pos[0] + 6, pos[1] + 4, 0xFFFFFFFF);
        end(g);
    }

    private static void targetHud(GuiGraphics g, Player t) {
        String name = t.getName().getString();
        int w = Math.max(130, mc().font.width(name) + 36);
        int[] pos = place(g, "target", 5, 60, w, 38);
        int x = pos[0], y = pos[1];
        Draw.panel(g, x, y, w, 38);
        Draw.text(g, name, x + 8, y + 6, 0xFFFFFFFF);
        Draw.text(g, String.format("HP: %.1f", t.getHealth()), x + 8, y + 17, 0xFFAAAAAA);
        float part = Math.max(0, Math.min(1, t.getHealth() / t.getMaxHealth()));
        Draw.round(g, x + 8, y + 29, w - 16, 5, 2, 0xFF2A2A36);
        Draw.round(g, x + 8, y + 29, (int) ((w - 16) * part), 5, 2, Config.argb("hpColor"));
        if (!t.getMainHandItem().isEmpty()) g.renderItem(t.getMainHandItem(), x + w - 24, y + 7);
        end(g);
    }

    private static void youInfo(GuiGraphics g) {
        int ping = 0;
        if (mc().getConnection() != null) {
            PlayerInfo info = mc().getConnection().getPlayerInfo(mc().player.getUUID());
            if (info != null) ping = info.getLatency();
        }
        String[] parts = {"TeamVisuals", mc().player.getName().getString(), ping + " ms", mc().getFps() + " fps"};
        int w = 28;
        for (String s : parts) w += mc().font.width(s) + 12;
        int[] pos = place(g, "you", (g.guiWidth() - w) / 2, 4, w, 20);
        Draw.panel(g, pos[0], pos[1], w, 20);
        Draw.image(g, Draw.LOGO, pos[0] + 4, pos[1] + 2, 16, 16);
        int x = pos[0] + 26;
        for (int i = 0; i < parts.length; i++) {
            Draw.text(g, parts[i], x, pos[1] + 6, i == 0 ? Config.argb("accentColor") : 0xFFFFFFFF);
            x += mc().font.width(parts[i]) + 12;
        }
        end(g);
    }

    private static void potions(GuiGraphics g) {
        List<MobEffectInstance> effects = new ArrayList<>(mc().player.getActiveEffects());
        if (effects.isEmpty() && !editing()) return;
        List<String> lines = new ArrayList<>();
        int w = 90;
        for (MobEffectInstance e : effects) {
            int seconds = e.getDuration() / 20;
            String name = e.getEffect().value().getDisplayName().getString() + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "");
            String line = name + "  " + (e.isInfiniteDuration() ? "--:--" : String.format("%d:%02d", seconds / 60, seconds % 60));
            lines.add(line);
            w = Math.max(w, mc().font.width(line) + 14);
        }
        int h = 20 + Math.max(1, lines.size()) * 11;
        int[] pos = place(g, "potions", 5, 104, w, h);
        Draw.panel(g, pos[0], pos[1], w, h);
        Draw.text(g, "Potions", pos[0] + 7, pos[1] + 6, Config.argb("potionColor"));
        if (lines.isEmpty()) Draw.text(g, "No effects", pos[0] + 7, pos[1] + 19, 0xFFAAAAAA);
        for (int i = 0; i < lines.size(); i++) Draw.text(g, lines.get(i), pos[0] + 7, pos[1] + 19 + i * 11, 0xFFFFFFFF);
        end(g);
    }

    private static void list(GuiGraphics g) {
        List<String> names = new ArrayList<>(MenuScreen.enabledNames());
        if (names.isEmpty()) return;
        names.sort(Comparator.comparingInt((String s) -> mc().font.width(s)).reversed());
        int w = mc().font.width(names.get(0)) + 6;
        int[] pos = place(g, "list", g.guiWidth() - w - 2, 40, w, names.size() * 10);
        for (int i = 0; i < names.size(); i++) {
            Draw.text(g, names.get(i), pos[0] + w - mc().font.width(names.get(i)) - 3, pos[1] + i * 10, Config.wave("listColor", i * 0.4));
        }
        end(g);
    }

    private static void armor(GuiGraphics g) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        boolean any = false;
        for (EquipmentSlot s : slots) if (!mc().player.getItemBySlot(s).isEmpty()) any = true;
        if (!any && !editing()) return;
        int[] pos = place(g, "armor", g.guiWidth() / 2 + 100, g.guiHeight() - 24, 84, 22);
        Draw.panel(g, pos[0], pos[1], 84, 22);
        for (int i = 0; i < 4; i++) item(g, mc().player.getItemBySlot(slots[i]), pos[0] + 4 + i * 20, pos[1] + 3);
        end(g);
    }

    private static void item(GuiGraphics g, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        g.renderItem(stack, x, y);
        g.renderItemDecorations(mc().font, stack, x, y);
    }

    public static void hotbar(GuiGraphics g) {
        if (mc().player == null) return;
        int[] pos = place(g, "hotbar", g.guiWidth() / 2 - 91, g.guiHeight() - 22, 182, 22);
        Draw.panel(g, pos[0], pos[1], 182, 21);
        Draw.round(g, pos[0] + 1 + mc().player.getInventory().getSelectedSlot() * 20, pos[1] + 1, 20, 19, 5, Config.argb("hotbarSelect"));
        for (int i = 0; i < 9; i++) item(g, mc().player.getInventory().getItem(i), pos[0] + 3 + i * 20, pos[1] + 2);
        ItemStack off = mc().player.getOffhandItem();
        if (!off.isEmpty()) {
            Draw.panel(g, pos[0] - 26, pos[1], 21, 21);
            item(g, off, pos[0] - 23, pos[1] + 2);
        }
        end(g);
    }

    public static void crosshair(GuiGraphics g) {
        if (!mc().options.getCameraType().isFirstPerson()) return;
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2, size = Config.get("crossSize"), gap = Config.get("crossGap"),
                t = Config.get("crossThickness"), s = -t / 2, c = Config.argb("crossColor");
        g.fill(x - gap - size, y + s, x - gap, y + s + t, c);
        g.fill(x + gap + 1, y + s, x + gap + 1 + size, y + s + t, c);
        g.fill(x + s, y - gap - size, x + s + t, y - gap, c);
        g.fill(x + s, y + gap + 1, x + s + t, y + gap + 1 + size, c);
        if (Config.on("crossDot")) g.fill(x + s, y + s, x + s + t, y + s + t, c);
    }

    private static void scoreboard(GuiGraphics g) {
        Scoreboard board = mc().level.getScoreboard();
        Objective objective = board.getDisplayObjective(DisplaySlot.SIDEBAR);
        List<String> lines = new ArrayList<>();
        String title = "Server";
        if (objective != null) {
            title = objective.getDisplayName().getString();
            List<PlayerScoreEntry> entries = new ArrayList<>(board.listPlayerScores(objective));
            entries.removeIf(PlayerScoreEntry::isHidden);
            entries.sort(Comparator.comparingInt(PlayerScoreEntry::value).reversed());
            for (PlayerScoreEntry e : entries.subList(0, Math.min(15, entries.size()))) {
                var team = board.getPlayersTeam(e.owner());
                String name = team == null ? e.owner()
                        : team.getPlayerPrefix().getString() + e.owner() + team.getPlayerSuffix().getString();
                lines.add(name);
            }
        } else if (editing()) {
            lines.add("Тут будет табло сервера");
        } else {
            return;
        }
        int w = mc().font.width(title) + 20;
        for (String s : lines) w = Math.max(w, mc().font.width(s) + 14);
        int h = 20 + lines.size() * 10;
        int[] pos = place(g, "score", g.guiWidth() - w - 4, (g.guiHeight() - h) / 2, w, h);
        Draw.panel(g, pos[0], pos[1], w, h);
        Draw.text(g, title, pos[0] + 7, pos[1] + 6, Config.argb("accentColor"));
        for (int i = 0; i < lines.size(); i++) Draw.text(g, lines.get(i), pos[0] + 7, pos[1] + 18 + i * 10, 0xFFFFFFFF);
        end(g);
    }

    private static void watermark(GuiGraphics g) {
        String message = "welcome to 1.21";
        int w = 35 + mc().font.width(message);
        int[] pos = place(g, "mark", g.guiWidth() - w - 4, 5, w, 30);
        Draw.image(g, Draw.LOGO, pos[0], pos[1], 30, 30);
        Draw.text(g, "KRIFERTEAM", pos[0] + 35, pos[1], 0xFF00FFCC);
        Draw.text(g, message, pos[0] + 35, pos[1] + 10, 0xFFFFFFFF);
        Draw.text(g, "ONLY KRIFERTEAM", pos[0] + 35, pos[1] + 20, 0xFFAAAAAA);
        end(g);
    }

    private static void panelList(GuiGraphics g) {
        List<String> names = MenuScreen.enabledNames();
        boolean stats = Config.on("panelStats");
        int h = 52 + names.size() * 11 + (stats ? 24 : 0);
        int[] pos = place(g, "panel", 2, 2, 104, h);
        int x = pos[0], y = pos[1], accent = Config.color("panelColor"), text = Config.argb("panelText");
        Draw.round(g, x, y, 104, h, 4, (Config.get("panelAlpha") * 255 / 100) << 24);
        Draw.image(g, Draw.LOGO, x + 4, y + 3, 28, 28);
        Draw.text(g, "ВСЕМ ПРИВЕТ", x + 4, y + 32, 0xFF000000 | accent);
        Draw.text(g, "teamvisuals", x + 4, y + 42, Config.argb("logoColor"));
        int row = y + 52;
        for (String name : names) {
            g.fill(x, row, x + 2, row + 11, 0xFF000000 | accent);
            Draw.text(g, name, x + 6, row + 2, text);
            row += 11;
        }
        if (stats) {
            Runtime rt = Runtime.getRuntime();
            Draw.text(g, "FPS: " + mc().getFps(), x + 4, row + 3, text);
            Draw.text(g, "Memory: " + (rt.totalMemory() - rt.freeMemory()) * 100 / rt.maxMemory() + "%", x + 4, row + 13, text);
        }
        end(g);
    }

    private static void music(GuiGraphics g) {
        int[] pos = place(g, "music", g.guiWidth() / 2 - 80, 28, 160, 42);
        int x = pos[0], y = pos[1];
        Draw.panel(g, x, y, 160, 42);
        Draw.text(g, "< " + Music.name(-1), x + 6, y + 7, 0xFF999999);
        String next = Music.name(1) + " >";
        Draw.text(g, next, x + 154 - mc().font.width(next), y + 7, 0xFF999999);
        Draw.center(g, Music.name(0), x + 80, y + 19, Config.argb("accentColor"));
        Draw.round(g, x + 8, y + 33, 144, 4, 2, 0xFF2A2A36);
        Draw.round(g, x + 8, y + 33, (int) (144 * Music.progress()), 4, 2, Config.argb("accentColor"));
        end(g);
    }

    // ---- чат: перетаскивание и окошко настройки предмета ----
    private static final String[] LABELS = {"X", "Y", "Z", "Size", "Tilt"};
    private static final String[] KEYS = {"handX", "handY", "handZ", "handScale", "tiltZ"};
    private static final int[][] LIMITS = {{-20, 20, 1}, {-20, 20, 1}, {-20, 20, 1}, {50, 150, 10}, {-90, 90, 5}};
    private static boolean editorDown;

    public static void chatOverlay(GuiGraphics g, int width, int height, int mx, int my) {
        boolean editor = Config.on("handCustom");
        int x = width - 104, y = height / 2 - 60;
        boolean over = editor && mx >= x && my >= y && my < y + 120;
        boolean down = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (editor) {
            Draw.round(g, x, y, 100, 120, 8, 0xE0101018);
            Draw.text(g, "Hand Editor", x + 8, y + 5, Config.argb("accentColor"));
            for (int i = 0; i < KEYS.length; i++) {
                int row = y + 18 + i * 20;
                Draw.round(g, x + 4, row, 18, 16, 5, 0xFF2A2A38);
                Draw.round(g, x + 78, row, 18, 16, 5, 0xFF2A2A38);
                Draw.text(g, "-", x + 11, row + 4, 0xFFFFFFFF);
                Draw.text(g, "+", x + 84, row + 4, 0xFFFFFFFF);
                Draw.center(g, LABELS[i] + ": " + Config.get(KEYS[i]), x + 50, row + 4, 0xFFFFFFFF);
                if (down && !editorDown && over && my >= row && my < row + 16) {
                    int direction = mx < x + 22 ? -1 : mx >= x + 78 ? 1 : 0;
                    int value = Config.get(KEYS[i]) + direction * LIMITS[i][2];
                    Config.set(KEYS[i], Math.max(LIMITS[i][0], Math.min(LIMITS[i][1], value)));
                    Config.save();
                }
            }
        }
        editorDown = down;
        drag(mx, my, over);
    }
}
