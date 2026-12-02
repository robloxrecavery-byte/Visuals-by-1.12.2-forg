package com.teamvisuals.visuals;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class BlockESP {

    public static final int[][] COLORS = {
            {0, 191, 255},   // 1: Голубой
            {0, 255, 204},   // 2: Бирюзовый
            {255, 0, 0},     // 3: Красный
            {255, 255, 255}  // 4: Белый
    };

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (!VisualsMod.blockEspEnabled) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        float partialTicks = event.getPartialTicks();
        double viewX = mc.getRenderManager().viewerPosX;
        double viewY = mc.getRenderManager().viewerPosY;
        double viewZ = mc.getRenderManager().viewerPosZ;

        int radius = 15;
        BlockPos playerPos = mc.player.getPosition();

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableDepth();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        int[] color = COLORS[(VisualsMod.blockEspColorMode - 1) % COLORS.length];
        float r = color[0] / 255f;
        float g = color[1] / 255f;
        float b = color[2] / 255f;

        GL11.glColor4f(r, g, b, 0.4f);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    IBlockState state = mc.world.getBlockState(pos);
                    Block block = state.getBlock();

                    if (!block.isAir(state, mc.world, pos) && !block.getMaterial(state).isLiquid()) {
                        AxisAlignedBB bb = state.getBoundingBox(mc.world, pos).offset(pos).grow(0.01);

                        double minX = bb.minX - viewX;
                        double minY = bb.minY - viewY;
                        double minZ = bb.minZ - viewZ;
                        double maxX = bb.maxX - viewX;
                        double maxY = bb.maxY - viewY;
                        double maxZ = bb.maxZ - viewZ;

                        buffer.pos(minX, minY, minZ).endVertex(); buffer.pos(maxX, minY, minZ).endVertex(); buffer.pos(maxX, minY, maxZ).endVertex(); buffer.pos(minX, minY, maxZ).endVertex();
                        buffer.pos(minX, maxY, minZ).endVertex(); buffer.pos(minX, maxY, maxZ).endVertex(); buffer.pos(maxX, maxY, maxZ).endVertex(); buffer.pos(maxX, maxY, minZ).endVertex();
                        buffer.pos(minX, minY, minZ).endVertex(); buffer.pos(minX, maxY, minZ).endVertex(); buffer.pos(maxX, maxY, minZ).endVertex(); buffer.pos(maxX, minY, minZ).endVertex();
                        buffer.pos(minX, minY, maxZ).endVertex(); buffer.pos(maxX, minY, maxZ).endVertex(); buffer.pos(maxX, maxY, maxZ).endVertex(); buffer.pos(minX, maxY, maxZ).endVertex();
                        buffer.pos(minX, minY, minZ).endVertex(); buffer.pos(minX, minY, maxZ).endVertex(); buffer.pos(minX, maxY, maxZ).endVertex(); buffer.pos(minX, maxY, minZ).endVertex();
                        buffer.pos(maxX, minY, minZ).endVertex(); buffer.pos(maxX, maxY, minZ).endVertex(); buffer.pos(maxX, maxY, maxZ).endVertex(); buffer.pos(maxX, minY, maxZ).endVertex();
                    }
                }
            }
        }

        tessellator.draw();
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }
}