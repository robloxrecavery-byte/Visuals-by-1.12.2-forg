package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class LegitStrafe {

    private boolean hasJumped = false;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player != Minecraft.getMinecraft().player) return;
        if (!VisualsMod.legitStrafeEnabled) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;

        if (mc.player.onGround && mc.gameSettings.keyBindJump.isKeyDown()) {
            hasJumped = true;
        }

        if (!mc.player.onGround && hasJumped) {
            if (mc.gameSettings.keyBindLeft.isKeyDown() || mc.gameSettings.keyBindRight.isKeyDown()) {
                mc.player.motionX *= 1.02;
                mc.player.motionZ *= 1.02;
                hasJumped = false;
            }
        }
    }
}