package com.teamvisuals.visuals;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;

public class VisualsMenu extends GuiScreen {
    
    private int currentTab = 0; 
    private final String[] tabs = {"RENDER", "HUD", "PLAYER"};
    
    // Переменные для ползунка (скролла)
    private float scrollOffset = 0f;
    private boolean isDraggingScroll = false;
    private float dragStartY = 0;
    private float dragStartScroll = 0;
    
    // Переменные для раскрытия настроек
    private boolean blockEspExpanded = false;
    private boolean espExpanded = false;
    private boolean tracerExpanded = false;
    private boolean triggerBotExpanded = false;
    private boolean velocityExpanded = false;

    @Override
    public void initGui() { }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        drawGradientRect(0, 0, this.width, this.height, 0x80001133, 0x80003344);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int menuWidth = 500;
        int menuHeight = 300;
        int menuX = centerX - menuWidth / 2;
        int menuY = centerY - menuHeight / 2;

        // Рисуем общий фон меню
        Gui.drawRect(menuX, menuY, menuX + menuWidth, menuY + menuHeight, 0xEE0A0A14);
        
        // --- ЛЕВАЯ ПАНЕЛЬ (ВКЛАДКИ + СКРОЛЛ) ---
        int tabPanelWidth = 120;
        Gui.drawRect(menuX, menuY, menuX + tabPanelWidth, menuY + menuHeight, 0xEE05050A); // Темный фон для левой панели
        
        // Отрисовка вкладок с учетом скролла
        int tabStartY = menuY + 20 - (int)scrollOffset;
        for (int i = 0; i < tabs.length; i++) {
            int tabY = tabStartY + (i * 25);
            
            // Обрезаем вкладки, если они выходят за пределы панели (очень важно для скролла)
            if (tabY + 20 > menuY && tabY < menuY + menuHeight) {
                boolean isHovered = mouseX >= menuX + 5 && mouseX <= menuX + tabPanelWidth - 15 && mouseY >= tabY && mouseY <= tabY + 20;
                int tabColor = (currentTab == i) ? 0xFF00BFFF : (isHovered ? 0xFF0055AA : 0xFF111122);
                
                Gui.drawRect(menuX + 5, tabY, menuX + tabPanelWidth - 15, tabY + 20, tabColor);
                this.fontRenderer.drawStringWithShadow(tabs[i], menuX + 10, tabY + 6, 0xFFFFFF);
            }
        }
        
        // --- СКРОЛЛБАР (ПОЛЗУНОК) ---
        int scrollBarX = menuX + tabPanelWidth - 10;
        int scrollBarY = menuY + 5;
        int scrollBarWidth = 6;
        int scrollBarHeight = menuHeight - 10;
        Gui.drawRect(scrollBarX, scrollBarY, scrollBarX + scrollBarWidth, scrollBarY + scrollBarHeight, 0xFF1A1A22); // Фон ползунка
        
        // Вычисляем размер ползунка в зависимости от количества контента
        int totalContentHeight = tabs.length * 25 + 20; // Примерная высота контента
        int maxScroll = Math.max(0, totalContentHeight - menuHeight);
        float scrollProgress = maxScroll == 0 ? 0 : scrollOffset / maxScroll;
        int thumbHeight = Math.max(20, (int)((float)scrollBarHeight * (scrollBarHeight / (float)totalContentHeight)));
        int thumbY = scrollBarY + (int)((scrollBarHeight - thumbHeight) * scrollProgress);
        
        // Сам ползунок (синий)
        Gui.drawRect(scrollBarX, thumbY, scrollBarX + scrollBarWidth, thumbY + thumbHeight, 0xFF00BFFF);

        // --- ПРАВАЯ ПАНЕЛЬ (НАСТРОЙКИ) ---
        int contentX = menuX + tabPanelWidth + 20;
        int contentY = menuY + 20;
        
        if (currentTab == 0) drawRenderTab(contentX, contentY, mouseX, mouseY);
        else if (currentTab == 1) drawHudTab(contentX, contentY, mouseX, mouseY);
        else if (currentTab == 2) drawPlayerTab(contentX, contentY, mouseX, mouseY);

        drawCenteredString(this.fontRenderer, "VK: vk.com/kriferteam | Топ ХВХ", centerX, menuY + menuHeight - 15, 0x00FFCC);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawRenderTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Visual Settings", x + 170, y, 0x00BFFF);
        
        drawHeaderButton(x, y + 20, "Block ESP: " + (VisualsMod.blockEspEnabled ? "ON" : "OFF"), VisualsMod.blockEspEnabled, mouseX, mouseY);
        if (blockEspExpanded) drawSettingButton(x + 10, y + 45, "Color: " + getEspColorName(), 0xFF0055AA, mouseX, mouseY);

        drawHeaderButton(x, y + 75, "Player ESP: " + (VisualsMod.espEnabled ? "ON" : "OFF"), VisualsMod.espEnabled, mouseX, mouseY);
        if (espExpanded) {
            drawSettingButton(x + 10, y + 100, "Players: " + (VisualsMod.espPlayers ? "ON" : "OFF"), 0xFF0055AA, mouseX, mouseY);
            drawSettingButton(x + 10, y + 125, "Mobs: " + (VisualsMod.espMobs ? "ON" : "OFF"), 0xFF0055AA, mouseX, mouseY);
        }

        drawHeaderButton(x, y + 155, "Tracers: " + (VisualsMod.tracersEnabled ? "ON" : "OFF"), VisualsMod.tracersEnabled, mouseX, mouseY);
        if (tracerExpanded) {
            drawSettingButton(x + 10, y + 180, "Players: " + (VisualsMod.tracersPlayers ? "ON" : "OFF"), 0xFF0055AA, mouseX, mouseY);
            drawSettingButton(x + 10, y + 205, "Mobs: " + (VisualsMod.tracersMobs ? "ON" : "OFF"), 0xFF0055AA, mouseX, mouseY);
        }
        
        drawHeaderButton(x, y + 240, "FullBright: " + (VisualsMod.fullBrightEnabled ? "ON" : "OFF"), VisualsMod.fullBrightEnabled, mouseX, mouseY);
    }

    private void drawHudTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "HUD Settings", x + 170, y, 0x00BFFF);
        drawHeaderButton(x, y + 20, "Target HUD: " + (VisualsMod.targetHudEnabled ? "ON" : "OFF"), VisualsMod.targetHudEnabled, mouseX, mouseY);
    }

    private void drawPlayerTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Player Settings", x + 170, y, 0x00BFFF);
        
        drawHeaderButton(x, y + 20, "TriggerBot: " + (VisualsMod.triggerBotEnabled ? "ON" : "OFF"), VisualsMod.triggerBotEnabled, mouseX, mouseY);
        if (triggerBotExpanded) {
            drawSettingButton(x + 10, y + 45, "Mode: Crit Only", 0xFF0055AA, mouseX, mouseY);
        }

        drawHeaderButton(x, y + 80, "Velocity: " + (VisualsMod.velocityEnabled ? "ON" : "OFF"), VisualsMod.velocityEnabled, mouseX, mouseY);
        if (velocityExpanded) {
            drawSettingButton(x + 10, y + 105, "Horizontal: 0.0", 0xFF0055AA, mouseX, mouseY);
        }

        drawHeaderButton(x, y + 140, "Auto Armor: " + (VisualsMod.autoArmorEnabled ? "ON" : "OFF"), VisualsMod.autoArmorEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 170, "Legit Strafe: " + (VisualsMod.legitStrafeEnabled ? "ON" : "OFF"), VisualsMod.legitStrafeEnabled, mouseX, mouseY);
    }

    private void drawHeaderButton(int x, int y, String text, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + 340 && mouseY >= y && mouseY <= y + 20;
        int bgColor = enabled ? (hovered ? 0xFF0099FF : 0xFF0055AA) : (hovered ? 0xFF444455 : 0xFF222233);
        Gui.drawRect(x, y, x + 340, y + 20, bgColor);
        this.fontRenderer.drawStringWithShadow(text, x + 5, y + 6, 0xFFFFFF);
    }

    private void drawSettingButton(int x, int y, String text, int color, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + 320 && mouseY >= y && mouseY <= y + 20;
        int bgColor = hovered ? 0xFF333344 : 0xFF1A1A22;
        Gui.drawRect(x, y, x + 320, y + 20, bgColor);
        Gui.drawRect(x, y, x + 320, y + 1, color);
        this.fontRenderer.drawStringWithShadow(text, x + 5, y + 6, 0xAAAAAA);
    }

    private String getEspColorName() {
        if (VisualsMod.blockEspColorMode == 1) return "BLUE";
        if (VisualsMod.blockEspColorMode == 2) return "TURQUOISE";
        if (VisualsMod.blockEspColorMode == 3) return "RED";
        if (VisualsMod.blockEspColorMode == 4) return "WHITE";
        return "UNKNOWN";
    }

    // --- ОБРАБОТКА МЫШИ ---
    
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int menuWidth = 500;
        int menuHeight = 300;
        int menuX = centerX - menuWidth / 2;
        int menuY = centerY - menuHeight / 2;
        int tabPanelWidth = 120;
        int contentX = menuX + tabPanelWidth + 20;
        int contentY = menuY + 20;

        // --- ОБРАБОТКА ПОЛЗУНКА ---
        int scrollBarX = menuX + tabPanelWidth - 10;
        int scrollBarY = menuY + 5;
        int scrollBarWidth = 6;
        int scrollBarHeight = menuHeight - 10;
        
        if (mouseX >= scrollBarX && mouseX <= scrollBarX + scrollBarWidth && mouseY >= scrollBarY && mouseY <= scrollBarY + scrollBarHeight) {
            isDraggingScroll = true;
            dragStartY = mouseY;
            dragStartScroll = scrollOffset;
            return; // Прерываем, чтобы не кликать по вкладкам
        }

        // --- ОБРАБОТКА ВКЛАДОК ---
        int tabStartY = menuY + 20 - (int)scrollOffset;
        for (int i = 0; i < tabs.length; i++) {
            int tabY = tabStartY + (i * 25);
            if (tabY + 20 > menuY && tabY < menuY + menuHeight) {
                if (mouseX >= menuX + 5 && mouseX <= menuX + tabPanelWidth - 15 && mouseY >= tabY && mouseY <= tabY + 20) {
                    currentTab = i;
                    return;
                }
            }
        }

        // --- ОБРАБОТКА НАСТРОЕК СПРАВА ---
        if (currentTab == 0) {
            if (isHovered(mouseX, mouseY, contentX, contentY + 20, 340, 20)) {
                VisualsMod.blockEspEnabled = !VisualsMod.blockEspEnabled;
                blockEspExpanded = !blockEspExpanded;
            }
            if (blockEspExpanded && isHovered(mouseX, mouseY, contentX + 10, contentY + 45, 320, 20)) {
                VisualsMod.blockEspColorMode++;
                if (VisualsMod.blockEspColorMode > 4) VisualsMod.blockEspColorMode = 1;
            }

            if (isHovered(mouseX, mouseY, contentX, contentY + 75, 340, 20)) {
                VisualsMod.espEnabled = !VisualsMod.espEnabled;
                espExpanded = !espExpanded;
            }
            if (espExpanded) {
                if (isHovered(mouseX, mouseY, contentX + 10, contentY + 100, 320, 20)) VisualsMod.espPlayers = !VisualsMod.espPlayers;
                if (isHovered(mouseX, mouseY, contentX + 10, contentY + 125, 320, 20)) VisualsMod.espMobs = !VisualsMod.espMobs;
            }

            if (isHovered(mouseX, mouseY, contentX, contentY + 155, 340, 20)) {
                VisualsMod.tracersEnabled = !VisualsMod.tracersEnabled;
                tracerExpanded = !tracerExpanded;
            }
            if (tracerExpanded) {
                if (isHovered(mouseX, mouseY, contentX + 10, contentY + 180, 320, 20)) VisualsMod.tracersPlayers = !VisualsMod.tracersPlayers;
                if (isHovered(mouseX, mouseY, contentX + 10, contentY + 205, 320, 20)) VisualsMod.tracersMobs = !VisualsMod.tracersMobs;
            }

            if (isHovered(mouseX, mouseY, contentX, contentY + 240, 340, 20)) VisualsMod.fullBrightEnabled = !VisualsMod.fullBrightEnabled;
        } 
        else if (currentTab == 1) {
            if (isHovered(mouseX, mouseY, contentX, contentY + 20, 340, 20)) VisualsMod.targetHudEnabled = !VisualsMod.targetHudEnabled;
        } 
        else if (currentTab == 2) {
            if (isHovered(mouseX, mouseY, contentX, contentY + 20, 340, 20)) {
                VisualsMod.triggerBotEnabled = !VisualsMod.triggerBotEnabled;
                triggerBotExpanded = !triggerBotExpanded;
            }
            if (isHovered(mouseX, mouseY, contentX, contentY + 80, 340, 20)) {
                VisualsMod.velocityEnabled = !VisualsMod.velocityEnabled;
                velocityExpanded = !velocityExpanded;
            }
            if (isHovered(mouseX, mouseY, contentX, contentY + 140, 340, 20)) VisualsMod.autoArmorEnabled = !VisualsMod.autoArmorEnabled;
            if (isHovered(mouseX, mouseY, contentX, contentY + 170, 340, 20)) VisualsMod.legitStrafeEnabled = !VisualsMod.legitStrafeEnabled;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        
        // Логика перетаскивания ползунка
        if (isDraggingScroll) {
            int centerY = this.height / 2;
            int menuHeight = 300;
            int menuY = centerY - menuHeight / 2;
            int scrollBarHeight = menuHeight - 10;
            
            int totalContentHeight = tabs.length * 25 + 20;
            int maxScroll = Math.max(0, totalContentHeight - menuHeight);
            
            if (maxScroll > 0) {
                float deltaY = mouseY - dragStartY;
                // Вычисляем, насколько сдвинулся ползунок
                scrollOffset = dragStartScroll + (deltaY / (float)scrollBarHeight) * maxScroll;
                // Ограничиваем скролл
                if (scrollOffset < 0) scrollOffset = 0;
                if (scrollOffset > maxScroll) scrollOffset = maxScroll;
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        isDraggingScroll = false;
    }

    private boolean isHovered(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
            }
