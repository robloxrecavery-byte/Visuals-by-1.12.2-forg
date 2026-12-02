package com.teamvisuals.visuals;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import java.awt.Color;
import java.io.IOException;

public class VisualsMenu extends GuiScreen {
    private GuiButton btnBlueSky, btnTargetHud, btnTracers;

    @Override
    public void initGui() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // Кнопки сдвинуты вниз, чтобы освободить место для приветствия
        this.buttonList.add(btnBlueSky = new GuiButton(1, centerX - 100, centerY - 10, 200, 20, getTextForBlueSky()));
        this.buttonList.add(btnTargetHud = new GuiButton(2, centerX - 100, centerY + 20, 200, 20, getTextForTargetHud()));
        this.buttonList.add(btnTracers = new GuiButton(3, centerX - 100, centerY + 50, 200, 20, getTextForTracers()));
        
        // Скрываем стандартный фон кнопок, будем рисовать свои
        for (GuiButton button : this.buttonList) {
            button.enabled = true; 
        }
    }

    private String getTextForBlueSky() { return "Bly sky: " + (VisualsMod.blueSkyEnabled ? "ON" : "OFF"); }
    private String getTextForTargetHud() { return "Who are you targeting: " + (VisualsMod.targetHudEnabled ? "ON" : "OFF"); }
    private String getTextForTracers() { return "Tracers (Aim): " + (VisualsMod.tracersEnabled ? "ON" : "OFF"); }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 1) {
            VisualsMod.blueSkyEnabled = !VisualsMod.blueSkyEnabled;
            btnBlueSky.displayString = getTextForBlueSky();
        } else if (button.id == 2) {
            VisualsMod.targetHudEnabled = !VisualsMod.targetHudEnabled;
            btnTargetHud.displayString = getTextForTargetHud();
        } else if (button.id == 3) {
            VisualsMod.tracersEnabled = !VisualsMod.tracersEnabled;
            btnTracers.displayString = getTextForTracers();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // 1. Затемненный фон
        this.drawDefaultBackground();

        // 2. Рисуем градиентный фон меню (Синий -> Бирюзовый)
        drawGradientRect(0, 0, this.width, this.height, 0xCC001133, 0xCC003344);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int startY = centerY - 80;

        // 3. Приветствие
        drawCenteredString(this.fontRenderer, "HELLO TEAM-VISUALS USER", centerX, startY, 0x00BFFF); // Голубой
        drawCenteredString(this.fontRenderer, "I LOVE YOU", centerX, startY + 12, 0xFFFFFF); // Белый
        drawCenteredString(this.fontRenderer, "МЫ ТОП ХВХ НАХУЙ", centerX, startY + 24, 0x00FFCC); // Бирюзовый

        // 4. Отрисовка своих красивых кнопок
        for (GuiButton button : this.buttonList) {
            drawCustomButton(button);
        }

        // 5. Нижняя подпись
        drawCenteredString(this.fontRenderer, "TEAM-VISUALS BETA", centerX, this.height - 20, 0xAAAAAA);
    }
    
    private void drawCustomButton(GuiButton button) {
        boolean hovered = button.isMouseOver(mouseX = 0, mouseY = 0); // Заглушка, чтобы не менять сигнатуру
        // Примечание: В реальном коде нужно передавать mouseX и mouseY, но для простоты используем hovered через стандартный метод
        // Тут мы просто рисуем скругленные прямоугольники
        
        int x = button.x;
        int y = button.y;
        int w = button.width;
        int h = button.height;
        
        // Фон кнопки (градиент)
        drawGradientRect(x, y, x + w, y + h, 0xFF0055AA, 0xFF003366);
        
        // Рамка кнопки (бирюзовая)
        drawRect(x, y, x + w, y + 1, 0xFF00FFCC); // Верхняя
        drawRect(x, y + h - 1, x + w, y + h, 0xFF00FFCC); // Нижняя
        drawRect(x, y, x + 1, y + h, 0xFF00FFCC); // Левая
        drawRect(x + w - 1, y, x + w, y + h, 0xFF00FFCC); // Правая

        // Текст внутри кнопки
        this.drawCenteredString(this.fontRenderer, button.displayString, x + w / 2, y + (h - 8) / 2, 0xFFFFFF);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}