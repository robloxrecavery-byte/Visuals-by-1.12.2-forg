package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

/** Цвет неба и тумана в обычном мире. */
public class SkyColor {

    private final IRenderHandler sky = new IRenderHandler() {
        @Override
        public void render(float partialTicks, WorldClient world, Minecraft mc) {
            drawSky(Settings.color("skyColor"));
        }
    };

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        WorldClient world = Minecraft.getMinecraft().world;
        if (event.phase != TickEvent.Phase.END || world == null) return;
        if (world.provider.getDimension() != 0) return;

        if (Settings.on("sky")) {
            if (world.provider.getSkyRenderer() == null) world.provider.setSkyRenderer(sky);
        } else if (world.provider.getSkyRenderer() == sky) {
            world.provider.setSkyRenderer(null);
        }
    }

    @SubscribeEvent
    public void onFogColor(EntityViewRenderEvent.FogColors event) {
        if (!Settings.on("fog") || event.getState().getMaterial().isLiquid()) return;
        int c = Settings.color("fogColor");
        event.setRed(Settings.red(c));
        event.setGreen(Settings.green(c));
        event.setBlue(Settings.blue(c));
    }

    // Небо - одноцветный куб вокруг камеры
    private static void drawSky(int c) {
        GlStateManager.disableTexture2D();
        GlStateManager.disableFog();
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        GlStateManager.color(Settings.red(c), Settings.green(c), Settings.blue(c), 1.0f);

        double s = 100.0;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        // низ и верх
        buf.pos(-s, -s, -s).endVertex(); buf.pos(s, -s, -s).endVertex(); buf.pos(s, -s, s).endVertex(); buf.pos(-s, -s, s).endVertex();
        buf.pos(-s, s, -s).endVertex(); buf.pos(-s, s, s).endVertex(); buf.pos(s, s, s).endVertex(); buf.pos(s, s, -s).endVertex();
        // стороны
        buf.pos(-s, -s, -s).endVertex(); buf.pos(-s, s, -s).endVertex(); buf.pos(s, s, -s).endVertex(); buf.pos(s, -s, -s).endVertex();
        buf.pos(-s, -s, s).endVertex(); buf.pos(s, -s, s).endVertex(); buf.pos(s, s, s).endVertex(); buf.pos(-s, s, s).endVertex();
        buf.pos(-s, -s, -s).endVertex(); buf.pos(-s, -s, s).endVertex(); buf.pos(-s, s, s).endVertex(); buf.pos(-s, s, -s).endVertex();
        buf.pos(s, -s, -s).endVertex(); buf.pos(s, s, -s).endVertex(); buf.pos(s, s, s).endVertex(); buf.pos(s, -s, s).endVertex();
        tessellator.draw();

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableFog();
        GlStateManager.enableTexture2D();
    }
}
