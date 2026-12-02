package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderEvents {

    // 1. СИНЕЕ НЕБО (Меняет туман и цвет неба)
    @SubscribeEvent
    public void onFogColor(EntityViewRenderEvent.FogColors event) {
        if (VisualsMod.blueSkyEnabled) {
            event.setRed(0.0f);
            event.setGreen(0.5f); // Голубой оттенок
            event.setBlue(1.0f);  // Синий
        }
    }

    // 2. ОВЕРЛЕЙ (Прицел и Ник)
    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        ScaledResolution sr = event.getResolution();
        int centerX = sr.getScaledWidth() / 2;
        int centerY = sr.getScaledHeight() / 2;

        RayTraceResult result = mc.player.rayTrace(60.0D, event.getPartialTicks());
        Entity target = (result != null && result.typeOfHit == RayTraceResult.Type.ENTITY) ? result.entityHit : null;

        if (VisualsMod.targetHudEnabled) {
            // Рисуем круг вокруг прицела, если навелись на игрока
            if (target instanceof EntityPlayer) {
                drawAimIndicator(centerX, centerY, 0x00BFFF, true); // Синий
                drawTargetHud(target, centerX, centerY);
            } else {
                drawAimIndicator(centerX, centerY, 0xFFFFFF, false); // Белый, полупрозрачный
            }
        }
    }

    private void drawAimIndicator(int cx, int cy, int color, boolean filled) {
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableDepth();
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        int radius = 10;
        int segments = 30;
        float a = ((color >> 24) & 0xFF) / 255f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        GL11.glColor4f(r, g, b, filled ? 0.3f : a); // Полупрозрачность
        GL11.glLineWidth(2.0f);

        GL11.glBegin(filled ? GL11.GL_TRIANGLE_FAN : GL11.GL_LINE_LOOP);
        if (filled) GL11.glVertex2f(cx, cy);

        for (int i = 0; i <= segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            GL11.glVertex2f((float) (cx + Math.cos(angle) * radius), (float) (cy + Math.sin(angle) * radius));
        }
        GL11.glEnd();
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void drawTargetHud(Entity target, int cx, int cy) {
        String name = target.getName();
        int textWidth = Minecraft.getMinecraft().fontRenderer.getStringWidth(name);

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        // Синий фон
        drawRect(cx - textWidth / 2 - 4, cy - 30, cx + textWidth / 2 + 4, cy - 18, 0x8000BFFF);
        // Текст
        Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(name, cx - textWidth / 2, cy - 27, 0xFFFFFF);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}