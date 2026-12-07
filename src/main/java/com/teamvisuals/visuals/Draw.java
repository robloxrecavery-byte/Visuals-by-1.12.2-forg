package com.teamvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class Draw {
    public static final Identifier LOGO = id("textures/gui/logo.png");

    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath("teamvisuals", path); }

    /** Закруглённый прямоугольник, color 0xAARRGGBB */
    public static void round(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.min(radius, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    /** Фон HUD: общий цвет, прозрачность и стекло */
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        int alpha = (Config.get("hudAlpha") * 255 / 100) << 24;
        if (Config.on("hudGlass")) round(g, x - 1, y - 1, w + 2, h + 2, 7, 0x38FFFFFF);
        round(g, x, y, w, h, 6, alpha | Config.color("hudColor"));
        if (Config.on("hudGlass")) g.fill(x + 6, y, x + w - 6, y + 1, 0xA0FFFFFF);
    }

    public static void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(Minecraft.getInstance().font, s, x, y, color, true);
    }

    public static void center(GuiGraphics g, String s, int x, int y, int color) {
        text(g, s, x - Minecraft.getInstance().font.width(s) / 2, y, color);
    }

    /** Надпись, где каждая буква своего оттенка */
    public static void gradient(GuiGraphics g, String s, int x, int y, double shift) {
        for (int i = 0; i < s.length(); i++) {
            String letter = "§l" + s.charAt(i);
            text(g, letter, x, y, Config.wave("accentColor", i * 0.3 + shift));
            x += Minecraft.getInstance().font.width(letter);
        }
    }

    public static void image(GuiGraphics g, Identifier texture, int x, int y, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, w, h, w, h);
    }
}
