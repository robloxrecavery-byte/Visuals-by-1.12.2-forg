package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public class Modules {
    private final Minecraft mc = Minecraft.getMinecraft();

    // ================= 1. КОМБАТ =================
    @SubscribeEvent
    public void onKillAura(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.killAuraEnabled || event.player != mc.player) return;
        if (mc.player.fallDistance > 0.15f) return;
        for (EntityPlayer player : mc.world.playerEntities) {
            if (player != mc.player && mc.player.getDistance(player) < 3.5f) {
                if (mc.player.getCooledAttackStrength(2) == 1) {
                    mc.playerController.attackEntity(mc.player, player);
                    mc.player.swingArm(EnumHand.MAIN_HAND);
                    mc.player.resetCooldown();
                }
            }
        }
    }

    @SubscribeEvent
    public void onCriticals(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.criticalsEnabled || event.player != mc.player) return;
        double x = mc.player.posX, y = mc.player.posY, z = mc.player.posZ;
        mc.player.setPosition(x, y + 0.04, z);
        mc.player.connection.sendPacket(new CPacketPlayer.Position(x, y + 0.01, z, true));
        mc.player.connection.sendPacket(new CPacketPlayer.Position(x, y, z, false));
    }

    @SubscribeEvent
    public void onAimbot(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.aimbotEnabled || mc.world == null || mc.player == null) return;
        for (EntityPlayer entPlayer : mc.world.playerEntities) {
            if (entPlayer == mc.player || entPlayer.isInvisible()) continue;
            if (mc.player.getDistance(entPlayer) < 3F && mc.player.canEntityBeSeen(entPlayer)) {
                float[] rot = getRotations(entPlayer);
                mc.player.rotationYaw = rot[0];
                mc.player.rotationPitch = rot[1] + 1.0F;
            }
        }
    }

    @SubscribeEvent
    public void onAimAssist(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.player == null) return;
        if (VisualsMod.aimAssistEnabled) {
            if (mc.objectMouseOver != null && mc.objectMouseOver.entityHit != null) {
                mc.gameSettings.mouseSensitivity = 0.01f;
            }
        }
    }

    // ================= 2. ДВИЖЕНИЕ =================
    private int flyMode = 0;
    
    @SubscribeEvent
    public void onFly(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.flyEnabled || event.player != mc.player) return;
        
        if (flyMode == 0) { // Vanilla
            mc.player.capabilities.allowFlying = true;
            mc.player.capabilities.isFlying = true;
        } else if (flyMode == 1) { // Redesky
            mc.player.fallDistance = 0.0f;
            mc.player.motionX = 0; mc.player.motionZ = 0;
            mc.player.motionY = -0.05;
            if (mc.gameSettings.keyBindJump.isKeyDown()) mc.player.motionY += 0.06;
            if (mc.gameSettings.keyBindSneak.isKeyDown()) mc.player.motionY -= 0.4;
        } else if (flyMode == 2) { // Matrix
            mc.player.fallDistance = 0.0f;
            mc.player.motionX = 0; mc.player.motionZ = 0;
            mc.player.motionY = -0.01;
            if (mc.gameSettings.keyBindJump.isKeyDown()) mc.player.motionY += 1.0;
            if (mc.gameSettings.keyBindSneak.isKeyDown()) mc.player.motionY -= 1.0;
        }
    }

    public void flyOnDisable() {
        if (mc.player == null) return;
        if (flyMode == 0) {
            mc.player.capabilities.isFlying = false;
            mc.player.capabilities.allowFlying = false;
        } else if (flyMode == 1 || flyMode == 2) {
            mc.player.connection.sendPacket(new CPacketPlayer(false));
        }
    }

    public void flyNextMode() {
        flyMode++;
        if (flyMode > 2) flyMode = 0;
    }

    public String flyGetModeName() {
        return flyMode == 0 ? "Vanilla" : (flyMode == 1 ? "Redesky" : "Matrix");
    }

    @SubscribeEvent
    public void onSpeed(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.speedEnabled || event.player != mc.player) return;
        if (mc.player.onGround && mc.player.moveForward > 0) {
            mc.player.jump();
            mc.player.motionX *= 1.085f;
            mc.player.motionZ *= 1.085f;
        }
    }

    @SubscribeEvent
    public void onNoFall(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.noFallEnabled || event.player != mc.player) return;
        if (mc.player.fallDistance > 2.0f) {
            mc.player.connection.sendPacket(new CPacketPlayer(true));
        }
    }

    @SubscribeEvent
    public void onJesus(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.jesusEnabled || event.player != mc.player) return;
        if (mc.world.getBlockState(new BlockPos(mc.player.posX, mc.player.posY - 0.1, mc.player.posZ)).getBlock() == Blocks.WATER) {
            mc.player.onGround = true;
            mc.player.motionY = 0.1;
        }
        if (mc.player.isInWater() || mc.player.isInLava()) mc.player.onGround = true;
    }

    @SubscribeEvent
    public void onWaterJump(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.waterJumpEnabled || event.player != mc.player) return;
        if (mc.world.getBlockState(new BlockPos(mc.player.posX, mc.player.posY - 0.5, mc.player.posZ)).getBlock() == Blocks.WATER) {
            mc.player.motionY = 1.0;
            mc.player.onGround = true;
        }
    }

    @SubscribeEvent
    public void onInvWalk(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.invWalkEnabled || mc.currentScreen == null) return;
        if (mc.currentScreen instanceof net.minecraft.client.gui.GuiChat) return;
        
        // Используем правильный метод для 1.12.2
        net.minecraft.client.settings.KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode()));
        net.minecraft.client.settings.KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode()));
        net.minecraft.client.settings.KeyBinding.setKeyBindState(mc.gameSettings.keyBindLeft.getKeyCode(), Keyboard.isKeyDown(mc.gameSettings.keyBindLeft.getKeyCode()));
        net.minecraft.client.settings.KeyBinding.setKeyBindState(mc.gameSettings.keyBindRight.getKeyCode(), Keyboard.isKeyDown(mc.gameSettings.keyBindRight.getKeyCode()));
        net.minecraft.client.settings.KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode()));
    }

    // ================= 3. ВСЯКИЙ МУСОР =================
    @SubscribeEvent
    public void onAntiBot(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.antiBotEnabled || mc.world == null) return;
        for (Entity entity : mc.world.loadedEntityList) {
            if (entity instanceof EntityPlayer && entity != mc.player && entity.isInvisible()) {
                mc.world.removeEntity(entity);
            }
        }
    }

    @SubscribeEvent
    public void onAntiAim(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !VisualsMod.antiAimEnabled || event.player != mc.player) return;
        mc.player.rotationYawHead += 10f;
        mc.player.renderYawOffset += 10f;
    }

    // Вспомогательный метод для Аимбота
    private float[] getRotations(Entity entity) {
        double diffX = entity.posX - mc.player.posX;
        double diffZ = entity.posZ - mc.player.posZ;
        double diffY = entity.posY + entity.getEyeHeight() - (mc.player.posY + mc.player.getEyeHeight());
        double dist = MathHelper.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float) (Math.atan2(diffZ, diffX) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(diffY, dist) * 180.0D / Math.PI);
        return new float[]{
            mc.player.rotationYaw + MathHelper.wrapDegrees(yaw - mc.player.rotationYaw),
            mc.player.rotationPitch + MathHelper.wrapDegrees(pitch - mc.player.rotationPitch)
        };
    }
    }
