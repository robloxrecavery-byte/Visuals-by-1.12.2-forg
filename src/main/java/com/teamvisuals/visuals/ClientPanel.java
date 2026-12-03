package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Левая панель: логотип, сообщение, список функций и статистика. */
public class ClientPanel {

    public static final int WIDTH = 104;
    private static final ResourceLocation LOGO = new ResourceLocation("visuals", "textures/gui/logo.png");

    // {название, ключ настройки}
    private static final String[][] MODULES = {
            {"Block Outline", "outline"}, {"Crosshair", "crosshair"}, {"Custom Sky", "sky"},
            {"Custom Fog", "fog"}, {"FullBright", "fullBright"}, {"Target HUD", "targetHud"},
            {"YOU INFO", "youInfo"}, {"Watermark", "watermark"}
    };

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || !Settings.on("panel")) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null || mc.gameSettings.showDebugInfo) return;

        int accent = Settings.color("panelColor");
        int text = Settings.color("panelText");
        int background = (Settings.get("panelAlpha") * 255 / 100) << 24;

        // Логотип (цвет White = оригинальные цвета картинки)
        int logo = Settings.color("logoColor");
        GlStateManager.enableBlend();
        GlStateManager.color(Settings.red(logo), Settings.green(logo), Settings.blue(logo), 1.0f);
        mc.getTextureManager().bindTexture(LOGO);
        Gui.drawModalRectWithCustomSizedTexture(4, 3, 0, 0, 36, 36, 36, 36);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();

        // Сообщение
        mc.fontRenderer.drawStringWithShadow("ВСЕМ ПРИВЕТ", 4, 42, accent);
        mc.fontRenderer.drawStringWithShadow("ЭТО БЕТА ТЕСТ", 4, 52, text);
        mc.fontRenderer.drawStringWithShadow("teamvisuals", 4, 62, accent);

        // Список функций: включённые выделены цветом панели
        int y = 74;
        for (String[] module : MODULES) {
            Gui.drawRect(2, y, WIDTH, y + 11, Settings.on(module[1]) ? (0xD0000000 | accent) : background);
            Gui.drawRect(2, y, 3, y + 11, 0xFF000000 | accent);
            mc.fontRenderer.drawStringWithShadow(module[0], 6, y + 2, text);
            y += 11;
        }

        if (Settings.on("panelStats")) drawStats(mc, event.getResolution().getScaledHeight(), text);
    }

    private void drawStats(Minecraft mc, int screenHeight, int color) {
        double dx = mc.player.posX - mc.player.prevPosX;
        double dz = mc.player.posZ - mc.player.prevPosZ;
        Runtime runtime = Runtime.getRuntime();
        long memory = (runtime.totalMemory() - runtime.freeMemory()) * 100 / runtime.maxMemory();

        String[] lines = {
                String.format("BPS: %.1f", Math.sqrt(dx * dx + dz * dz) * 20),
                "FPS: " + Minecraft.getDebugFPS(),
                "Memory: " + memory + "%",
                String.format("XYZ: %.0f %.0f %.0f", mc.player.posX, mc.player.posY, mc.player.posZ)
        };
        int y = screenHeight - lines.length * 10 - 2;
        for (String line : lines) {
            mc.fontRenderer.drawStringWithShadow(line, 3, y, color);
            y += 10;
        }
    }
}
