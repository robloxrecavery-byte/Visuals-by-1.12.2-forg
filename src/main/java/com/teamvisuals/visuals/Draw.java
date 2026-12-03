package com.teamvisuals.visuals;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public class Draw {

    /** Прямоугольник с закруглёнными углами. color в формате 0xAARRGGBB. */
    public static void roundRect(float x, float y, float width, float height, float radius, int color) {
        if (width <= 0 || height <= 0) return;
        float r = Math.min(radius, Math.min(width, height) / 2f);
        float x2 = x + width, y2 = y + height;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(Settings.red(color), Settings.green(color), Settings.blue(color), ((color >>> 24) & 0xFF) / 255f);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();
        buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);
        corner(buf, x + r, y2 - r, r, 180);  // нижний левый
        corner(buf, x2 - r, y2 - r, r, 90);  // нижний правый
        corner(buf, x2 - r, y + r, r, 360);  // верхний правый
        corner(buf, x + r, y + r, r, 270);   // верхний левый
        tessellator.draw();

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    private static void corner(BufferBuilder buf, float cx, float cy, float r, int startAngle) {
        for (int i = 0; i <= 90; i += 15) {
            double a = Math.toRadians(startAngle - i);
            buf.pos(cx + Math.cos(a) * r, cy + Math.sin(a) * r, 0).endVertex();
        }
    }
}
