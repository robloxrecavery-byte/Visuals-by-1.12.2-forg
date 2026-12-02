package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class PlayerUtils {

    @SubscribeEvent
    public void onVelocity(LivingEvent.LivingUpdateEvent event) {
        if (!VisualsMod.velocityEnabled) return;
        if (event.getEntityLiving() == Minecraft.getMinecraft().player) {
            Minecraft.getMinecraft().player.motionX *= 0.1;
            Minecraft.getMinecraft().player.motionZ *= 0.1;
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!VisualsMod.autoArmorEnabled || event.phase != TickEvent.Phase.END) return;
        if (event.player != Minecraft.getMinecraft().player) return;

        EntityPlayer player = event.player;
        
        for (int i = 0; i < player.inventory.mainInventory.size(); i++) {
            ItemStack stack = player.inventory.mainInventory.get(i);
            if (stack.getItem() instanceof ItemArmor) {
                ItemArmor armor = (ItemArmor) stack.getItem();
                EntityEquipmentSlot slot = armor.getEquipmentSlot();
                ItemStack current = player.getItemStackFromSlot(slot);
                
                if (current.isEmpty() || 
                   (current.getItem() instanceof ItemArmor && ((ItemArmor)current.getItem()).damageReduceAmount < armor.damageReduceAmount)) {
                    player.setItemStackToSlot(slot, stack.copy());
                    player.inventory.mainInventory.set(i, current);
                }
            }
        }
    }
}