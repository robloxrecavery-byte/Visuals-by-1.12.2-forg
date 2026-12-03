package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderEvents {
    
    private static final ResourceLocation LOGO_TEXTURE = new ResourceLocation("visuals", "textures/gui/logo.png");

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        ScaledResolution sr = event.getResolution();
        boolean panel = Settings.on("panel");
        int leftEdge = panel ? ClientPanel.WIDTH + 4 : 5;

        // Цель под прицелом (на обычной дистанции удара)
        RayTraceResult result = mc.objectMouseOver;
        if (Settings.on("targetHud") && result != null
                && result.typeOfHit == RayTraceResult.Type.ENTITY
                && result.entityHit instanceof EntityPlayer) {
            drawTargetHud((EntityPlayer) result.entityHit, Math.max(Settings.get("hudX"), leftEdge), Settings.get("hudY"));
        }
        if (Settings.on("watermark")) drawWatermark(sr);
        if (Settings.on("youInfo")) drawYouInfo(leftEdge, 26);

        int line = 5;
        if (Settings.on("fps")) {
            mc.fontRenderer.drawStringWithShadow("FPS: " + Minecraft.getDebugFPS(), leftEdge, line, 0xFFFFFF);
            line += 10;
        }
        if (Settings.on("coords")) {
            String xyz = String.format("XYZ: %.1f / %.1f / %.1f", mc.player.posX, mc.player.posY, mc.player.posZ);
            mc.fontRenderer.drawStringWithShadow(xyz, leftEdge, line, 0xFFFFFF);
        }
    }

    private void drawTargetHud(EntityPlayer target, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        String name = target.getName();
        float health = target.getHealth();
        float percent = Math.max(0.0f, Math.min(1.0f, health / target.getMaxHealth()));
        int width = Math.max(130, mc.fontRenderer.getStringWidth(name) + 36);
        int barWidth = width - 16;

        Draw.roundRect(x, y, width, 38, 7, 0xD0101018);
        mc.fontRenderer.drawStringWithShadow(name, x + 8, y + 6, 0xFFFFFF);
        mc.fontRenderer.drawStringWithShadow(String.format("HP: %.1f", health), x + 8, y + 17, 0xAAAAAA);

        // Полоска здоровья, цвет настраивается
        Draw.roundRect(x + 8, y + 29, barWidth, 5, 2.5f, 0xFF2A2A36);
        Draw.roundRect(x + 8, y + 29, barWidth * percent, 5, 2.5f, 0xFF000000 | Settings.color("hpColor"));

        ItemStack heldItem = target.getHeldItemMainhand();
        if (!heldItem.isEmpty()) {
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(heldItem, x + width - 24, y + 7);
            mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRenderer, heldItem, x + width - 24, y + 7, null);
            RenderHelper.disableStandardItemLighting();
        }
    }

    private void drawYouInfo(int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        int ping = 0;
        if (mc.getConnection() != null) {
            NetworkPlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUniqueID());
            if (info != null) ping = info.getResponseTime();
        }
        String name = mc.player.getName();
        String stats = "Ping: " + ping + " ms | FPS: " + Minecraft.getDebugFPS();
        int width = 40 + Math.max(mc.fontRenderer.getStringWidth(name), mc.fontRenderer.getStringWidth(stats));

        Draw.roundRect(x, y, width, 32, 7, 0xD0101018);

        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(LOGO_TEXTURE);
        Gui.drawModalRectWithCustomSizedTexture(x + 4, y + 4, 0, 0, 24, 24, 24, 24);
        GlStateManager.disableBlend();

        mc.fontRenderer.drawStringWithShadow(name, x + 33, y + 6, Settings.color("accentColor"));
        mc.fontRenderer.drawStringWithShadow(stats, x + 33, y + 18, 0xFFFFFF);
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