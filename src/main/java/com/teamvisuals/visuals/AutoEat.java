package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class AutoEat {

    private int oldSlot = -1;
    private int eatTicks = 0;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player != Minecraft.getMinecraft().player) return;
        if (!VisualsMod.autoEatEnabled) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;

        // Проверяем здоровье (10 сердец = 20 HP)
        if (player.getHealth() <= 20.0f) {
            // Ищем еду в хотбаре (слоты 0-8)
            int foodSlot = findFoodInHotbar(player);
            
            if (foodSlot != -1) {
                // Если еда найдена, переключаемся на неё
                if (oldSlot == -1) {
                    oldSlot = player.inventory.currentItem;
                }
                
                // Если мы не на этом слоте, переключаемся
                if (player.inventory.currentItem != foodSlot) {
                    player.inventory.currentItem = foodSlot;
                }

                // Зажимаем кнопку "Использовать предмет" (ПКМ)
                mc.gameSettings.keyBindUseItem.setPressed(true);
                
                // Считаем тики, чтобы не сломать анимацию
                eatTicks++;
                if (eatTicks >= 32) { // Примерно 1.6 секунды (время поедания)
                    eatTicks = 0;
                }
            } else {
                // Если еды нет, отпускаем кнопку
                mc.gameSettings.keyBindUseItem.setPressed(false);
                restoreSlot(player);
            }
        } else {
            // Если здоровье в норме, отпускаем кнопку и возвращаем слот
            mc.gameSettings.keyBindUseItem.setPressed(false);
            restoreSlot(player);
        }
    }

    private int findFoodInHotbar(EntityPlayer player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() instanceof ItemFood) {
                return i;
            }
        }
        return -1;
    }

    private void restoreSlot(EntityPlayer player) {
        if (oldSlot != -1) {
            player.inventory.currentItem = oldSlot;
            oldSlot = -1;
            eatTicks = 0;
        }
    }
  }
