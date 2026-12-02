package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class TriggerBot {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!VisualsMod.triggerBotEnabled) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        RayTraceResult result = mc.objectMouseOver;
        if (result != null && result.typeOfHit == RayTraceResult.Type.ENTITY) {
            Entity target = result.entityHit;

            if (target instanceof EntityLivingBase) {
                EntityLivingBase livingTarget = (EntityLivingBase) target;
                if (livingTarget.getHealth() > 0) {
                    if (mc.player.getCooledAttackStrength(0.5f) >= 0.99f) {
                        mc.player.swingArm(EnumHand.MAIN_HAND);
                        mc.playerController.attackEntity(mc.player, livingTarget);
                        mc.player.resetCooldown();
                    }
                }
            }
        }
    }
}