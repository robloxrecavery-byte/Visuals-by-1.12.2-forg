package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderEvents {
    
    private static final ResourceLocation LOGO_TEXTURE = new ResourceLocation("visuals", "textures/gui/logo.png");

    @SubscribeEvent
    public void onFogColor(EntityViewRenderEvent.FogColors event) {
        if (VisualsMod.skyColorMode == 1) { event.setRed(0.0f); event.setGreen(0.4f); event.setBlue(1.0f); }
        else if (VisualsMod.skyColorMode == 2) { event.setRed(0.2f); event.setGreen(0.6f); event.setBlue(1.0f); }
        else if (VisualsMod.skyColorMode == 3) { event.setRed(0.0f); event.setGreen(0.8f); event.setBlue(0.8f); }
        else if (VisualsMod.skyColorMode == 4) { event.setRed(1.0f); event.setGreen(0.4f); event.setBlue(0.0f); }
        else if (VisualsMod.skyColorMode == 5) { event.setRed(0.5f); event.setGreen(0.0f); event.setBlue(1.0f); }
        else if (VisualsMod.skyColorMode == 6) { event.setRed(0.1f); event.setGreen(0.0f); event.setBlue(0.3f); }
        else if (VisualsMod.skyColorMode == 7) { event.setRed(1.0f); event.setGreen(0.2f); event.setBlue(0.6f); }
        else if (VisualsMod.skyColorMode == 8) { event.setRed(1.0f); event.setGreen(0.0f); event.setBlue(0.0f); }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        ScaledResolution sr = event.getResolution();
        int cx = sr.getScaledWidth() / 2;
        int cy = sr.getScaledHeight() / 2;
        RayTraceResult result = mc.player.rayTrace(60.0D, event.getPartialTicks());
        Entity target = (result != null && result.typeOfHit == RayTraceResult.Type.ENTITY) ? result.entityHit : null;

        if (VisualsMod.targetHudEnabled) {
            if (target instanceof EntityPlayer) {
                drawAim(cx, cy, 0x00BFFF, true);
                drawTargetHud((EntityPlayer) target, VisualsMod.hudX, VisualsMod.hudY);
            } else {
                drawAim(cx, cy, 0xFFFFFF, false);
            }
        }
        drawWatermark(sr);
    }

    private void drawAim(int cx, int cy, int color, boolean filled) {
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableDepth();
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        float a = ((color >> 24) & 0xFF) / 255f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        GL11.glColor4f(r, g, b, filled ? 0.3f : a);
        GL11.glLineWidth(2.0f);
        GL11.glBegin(filled ? GL11.GL_TRIANGLE_FAN : GL11.GL_LINE_LOOP);
        if (filled) GL11.glVertex2f(cx, cy);
        for (int i = 0; i <= 30; i++) {
            double angle = 2 * Math.PI * i / 30;
            GL11.glVertex2f((float) (cx + Math.cos(angle) * 10), (float) (cy + Math.sin(angle) * 10));
        }
        GL11.glEnd();
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void drawTargetHud(EntityPlayer target, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        String name = target.getName();
        float health = target.getHealth();
        float maxHealth = target.getMaxHealth();
        int width = 120;
        int height = 30;

        Gui.drawRect(x, y, x + width, y + height, 0x80001133);
        mc.fontRenderer.drawStringWithShadow(name, x + 5, y + 3, 0x00BFFF);

        int barWidth = 80;
        int barHeight = 4;
        int barX = x + 5;
        int barY = y + 14;
        
        Gui.drawRect(barX, barY, barX + barWidth, barY + barHeight, 0xFF440000);
        float healthPercentage = health / maxHealth;
        int healthColor = healthPercentage > 0.5f ? 0xFF00FF00 : (healthPercentage > 0.2f ? 0xFFFFAA00 : 0xFFFF0000);
        Gui.drawRect(barX, barY, barX + (int)(barWidth * healthPercentage), barY + barHeight, healthColor);
        
        String hpText = String.format("%.1f", health);
        mc.fontRenderer.drawStringWithShadow(hpText, barX + barWidth + 5, y + 12, 0xFFFFFF);

        ItemStack heldItem = target.getHeldItemMainhand();
        if (!heldItem.isEmpty()) {
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(heldItem, x + width - 20, y + 5);
            mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRenderer, heldItem, x + width - 20, y + 5, null);
            RenderHelper.disableStandardItemLighting();
        }
    }

    private void drawWatermark(ScaledResolution sr) {
        Minecraft mc = Minecraft.getMinecraft();
        int x = sr.getScaledWidth() - 160;
        int y = 5;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(LOGO_TEXTURE);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, 30, 30, 30, 30);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();

        int textX = x + 35;
        mc.fontRenderer.drawStringWithShadow("KRIFERTEAM", textX, y, 0x00FFCC);
        mc.fontRenderer.drawStringWithShadow("YOOO GODEM ETO BETA TEST NOT AI!!", textX, y + 10, 0xFFFFFF);
        mc.fontRenderer.drawStringWithShadow("ONLY KRIFERTEAM", textX, y + 20, 0xAAAAAA);
    }
}