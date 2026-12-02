package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

public class VisualsMenu extends GuiScreen {
    
    private int currentTab = 0; 
    private final String[] tabs = {"COMBAT", "MOVEMENT", "RENDER", "PLAYER"};
    
    // Переменные для ползунка настроек
    private float scrollOffset = 0f;
    private boolean isDraggingScroll = false;
    private float dragStartY = 0;
    private float dragStartScroll = 0;
    
    // Максимальная высота контента в правой панели (для скролла)
    private final int maxContentHeight = 400; 
    private final int visibleHeight = 300;

    private boolean blockEspExpanded = false;
    private boolean espExpanded = false;
    private boolean tracerExpanded = false;
    
    @Override
    public void initGui() {
        if (OpenGlHelper.shadersSupported && mc.getRenderViewEntity() instanceof EntityPlayer) {
            if (mc.entityRenderer.theShaderGroup != null) {
                mc.entityRenderer.theShaderGroup.deleteShaderGroup();
            }
            mc.entityRenderer.loadShader(new ResourceLocation("shaders/post/blur.json"));
        }
    }

    @Override
    public void onGuiClosed() {
        if (mc.entityRenderer.theShaderGroup != null) {
            mc.entityRenderer.theShaderGroup.deleteShaderGroup();
            mc.entityRenderer.theShaderGroup = null;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawGradientRect(0, 0, this.width, this.height, 0x40000000, 0x40000000);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int menuWidth = 600;
        int menuHeight = 350;
        int menuX = centerX - menuWidth / 2;
        int menuY = centerY - menuHeight / 2;

        Gui.drawRect(menuX, menuY, menuX + menuWidth, menuY + menuHeight, 0xEE0A0A14);
        
        // --- ЛЕВАЯ ПАНЕЛЬ (ВКЛАДКИ) ---
        int tabPanelWidth = 120;
        Gui.drawRect(menuX, menuY, menuX + tabPanelWidth, menuY + menuHeight, 0xEE05050A);
        
        int tabStartY = menuY + 20;
        for (int i = 0; i < tabs.length; i++) {
            int tabY = tabStartY + (i * 25);
            boolean isHovered = mouseX >= menuX + 5 && mouseX <= menuX + tabPanelWidth - 15 && mouseY >= tabY && mouseY <= tabY + 20;
            int tabColor = (currentTab == i) ? 0xFF00BFFF : (isHovered ? 0xFF0055AA : 0xFF111122);
            Gui.drawRect(menuX + 5, tabY, menuX + tabPanelWidth - 15, tabY + 20, tabColor);
            this.fontRenderer.drawStringWithShadow(tabs[i], menuX + 10, tabY + 6, 0xFFFFFF);
        }

        // --- ПРАВАЯ ПАНЕЛЬ (НАСТРОЙКИ + ПОЛЗУНОК) ---
        int contentX = menuX + tabPanelWidth + 20;
        int contentY = menuY + 20;
        
        // Обрезаем область отрисовки, чтобы контент не вылезал за пределы меню
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((contentX) * 2, (mc.displayHeight - (contentY + visibleHeight) * 2), 360 * 2, visibleHeight * 2);

        // Отрисовка вкладок с учетом скролла
        int scrolledY = contentY - (int)scrollOffset;
        
        if (currentTab == 0) drawCombatTab(contentX, scrolledY, mouseX, mouseY);
        else if (currentTab == 1) drawMovementTab(contentX, scrolledY, mouseX, mouseY);
        else if (currentTab == 2) drawRenderTab(contentX, scrolledY, mouseX, mouseY);
        else if (currentTab == 3) drawPlayerTab(contentX, scrolledY, mouseX, mouseY);

        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        // Отрисовка ползунка
        int scrollBarX = menuX + menuWidth - 15;
        int scrollBarY = contentY;
        int scrollBarWidth = 6;
        int scrollBarHeight = visibleHeight;
        
        Gui.drawRect(scrollBarX, scrollBarY, scrollBarX + scrollBarWidth, scrollBarY + scrollBarHeight, 0xFF1A1A22);
        
        int maxScroll = Math.max(0, maxContentHeight - visibleHeight);
        float scrollProgress = maxScroll == 0 ? 0 : scrollOffset / maxScroll;
        int thumbHeight = Math.max(20, (int)((float)scrollBarHeight * (visibleHeight / (float)maxContentHeight)));
        int thumbY = scrollBarY + (int)((scrollBarHeight - thumbHeight) * scrollProgress);
        
        Gui.drawRect(scrollBarX, thumbY, scrollBarX + scrollBarWidth, thumbY + thumbHeight, 0xFF00BFFF);

        drawCenteredString(this.fontRenderer, "VK: vk.com/kriferteam | Топ ХВХ", centerX, menuY + menuHeight - 15, 0x00FFCC);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    // --- ОТРИСОВКА ВКЛАДОК ---
    private void drawCombatTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Combat", x + 170, y, 0x00BFFF);
        drawHeaderButton(x, y + 20, "KillAura: " + (VisualsMod.killAuraEnabled ? "ON" : "OFF"), VisualsMod.killAuraEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 50, "Aimbot: " + (VisualsMod.aimbotEnabled ? "ON" : "OFF"), VisualsMod.aimbotEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 80, "Criticals: " + (VisualsMod.criticalsEnabled ? "ON" : "OFF"), VisualsMod.criticalsEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 110, "AntiBot: " + (VisualsMod.antiBotEnabled ? "ON" : "OFF"), VisualsMod.antiBotEnabled, mouseX, mouseY);
    }

    private void drawMovementTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Movement", x + 170, y, 0x00BFFF);
        drawHeaderButton(x, y + 20, "Fly: " + (VisualsMod.flyEnabled ? "ON" : "OFF"), VisualsMod.flyEnabled, mouseX, mouseY);
        if (VisualsMod.flyEnabled) {
            drawSettingButton(x + 10, y + 45, "Mode: " + VisualsMod.modules.flyGetModeName(), 0xFF0055AA, mouseX, mouseY);
        }
        drawHeaderButton(x, y + 75, "Speed: " + (VisualsMod.speedEnabled ? "ON" : "OFF"), VisualsMod.speedEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 105, "NoFall: " + (VisualsMod.noFallEnabled ? "ON" : "OFF"), VisualsMod.noFallEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 135, "Jesus: " + (VisualsMod.jesusEnabled ? "ON" : "OFF"), VisualsMod.jesusEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 165, "WaterJump: " + (VisualsMod.waterJumpEnabled ? "ON" : "OFF"), VisualsMod.waterJumpEnabled, mouseX, mouseY);
    }

    private void drawRenderTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Visual Settings", x + 170, y, 0x00BFFF);
        
        drawHeaderButton(x, y + 20, "Block ESP: " + (VisualsMod.blockEspEnabled ? "ON" : "OFF"), VisualsMod.blockEspEnabled, mouseX, mouseY);
        if (blockEspExpanded) drawSettingButton(x + 10, y + 45, "Color: " + getEspColorName(), 0xFF0055AA, mouseX, mouseY);

        drawHeaderButton(x, y + 75, "Player ESP: " + (VisualsMod.espEnabled ? "ON" : "OFF"), VisualsMod.espEnabled, mouseX, mouseY);
        if (espExpanded) {
            drawSettingButton(x + 10, y + 100, "Players: " + (VisualsMod.espPlayers ? "ON" : "OFF"), 0xFF0055AA, mouseX, mouseY);
            drawSettingButton(x + 10, y + 125, "Mobs: " + (VisualsMod.espMobs ? "ON" : "OFF"), 0xFF0055AA, mouseX, mouseY);
            drawSettingButton(x + 10, y + 150, "Color: " + String.format("#%06X", (0xFFFFFF & VisualsMod.espColor)), 0xFF0055AA, mouseX, mouseY);
        }

        drawHeaderButton(x, y + 180, "Tracers: " + (VisualsMod.tracersEnabled ? "ON" : "OFF"), VisualsMod.tracersEnabled, mouseX, mouseY);
        if (tracerExpanded) {
            drawSettingButton(x + 10, y + 205, "Players: " + (VisualsMod.tracersPlayers ? "ON" : "OFF"), 0xFF0055AA, mouseX, mouseY);
            drawSettingButton(x + 10, y + 230, "Mobs: " + (VisualsMod.tracersMobs ? "ON" : "OFF"), 0xFF0055AA, mouseX, mouseY);
            drawSettingButton(x + 10, y + 255, "Color: " + String.format("#%06X", (0xFFFFFF & VisualsMod.tracersColor)), 0xFF0055AA, mouseX, mouseY);
        }
        
        drawHeaderButton(x, y + 285, "FullBright: " + (VisualsMod.fullBrightEnabled ? "ON" : "OFF"), VisualsMod.fullBrightEnabled, mouseX, mouseY);
    }

    private void drawPlayerTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Player Settings", x + 170, y, 0x00BFFF);
        drawHeaderButton(x, y + 20, "TriggerBot: " + (VisualsMod.triggerBotEnabled ? "ON" : "OFF"), VisualsMod.triggerBotEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 50, "Velocity: " + (VisualsMod.velocityEnabled ? "ON" : "OFF"), VisualsMod.velocityEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 80, "Auto Armor: " + (VisualsMod.autoArmorEnabled ? "ON" : "OFF"), VisualsMod.autoArmorEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 110, "Auto Eat: " + (VisualsMod.autoEatEnabled ? "ON" : "OFF"), VisualsMod.autoEatEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 140, "Legit Strafe: " + (VisualsMod.legitStrafeEnabled ? "ON" : "OFF"), VisualsMod.legitStrafeEnabled, mouseX, mouseY);
        drawHeaderButton(x, y + 170, "InvWalk: " + (VisualsMod.invWalkEnabled ? "ON" : "OFF"), VisualsMod.invWalkEnabled, mouseX, mouseY);
    }

    // --- ОТРИСОВКА КНОПОК ---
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

    // --- КЛИКИ ---
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int menuWidth = 600;
        int menuHeight = 350;
        int menuX = centerX - menuWidth / 2;
        int menuY = centerY - menuHeight / 2;
        int tabPanelWidth = 120;
        int contentX = menuX + tabPanelWidth + 20;
        int contentY = menuY + 20;

        // Обработка клика по ползунку
        int scrollBarX = menuX + menuWidth - 15;
        int scrollBarY = contentY;
        int scrollBarWidth = 6;
        int scrollBarHeight = visibleHeight;
        
        if (mouseX >= scrollBarX && mouseX <= scrollBarX + scrollBarWidth && mouseY >= scrollBarY && mouseY <= scrollBarY + scrollBarHeight) {
            isDraggingScroll = true;
            dragStartY = mouseY;
            dragStartScroll = scrollOffset;
            return;
        }

        // Обработка вкладок
        int tabStartY = menuY + 20;
        for (int i = 0; i < tabs.length; i++) {
            int tabY = tabStartY + (i * 25);
            if (mouseX >= menuX + 5 && mouseX <= menuX + tabPanelWidth - 15 && mouseY >= tabY && mouseY <= tabY + 20) {
                currentTab = i;
                scrollOffset = 0; // Сброс скролла при смене вкладки
                return;
            }
        }

        // Учитываем скролл для кликов по настройкам
        int scrolledY = contentY - (int)scrollOffset;

        // Combat
        if (currentTab == 0) {
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 20, 340, 20)) VisualsMod.killAuraEnabled = !VisualsMod.killAuraEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 50, 340, 20)) VisualsMod.aimbotEnabled = !VisualsMod.aimbotEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 80, 340, 20)) VisualsMod.criticalsEnabled = !VisualsMod.criticalsEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 110, 340, 20)) VisualsMod.antiBotEnabled = !VisualsMod.antiBotEnabled;
        }
        // Movement
        else if (currentTab == 1) {
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 20, 340, 20)) VisualsMod.flyEnabled = !VisualsMod.flyEnabled;
            if (VisualsMod.flyEnabled && isHovered(mouseX, mouseY, contentX + 10, scrolledY + 45, 320, 20)) VisualsMod.modules.flyNextMode();
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 75, 340, 20)) VisualsMod.speedEnabled = !VisualsMod.speedEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 105, 340, 20)) VisualsMod.noFallEnabled = !VisualsMod.noFallEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 135, 340, 20)) VisualsMod.jesusEnabled = !VisualsMod.jesusEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 165, 340, 20)) VisualsMod.waterJumpEnabled = !VisualsMod.waterJumpEnabled;
        }
        // Render
        else if (currentTab == 2) {
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 20, 340, 20)) {
                VisualsMod.blockEspEnabled = !VisualsMod.blockEspEnabled;
                blockEspExpanded = !blockEspExpanded;
            }
            if (blockEspExpanded && isHovered(mouseX, mouseY, contentX + 10, scrolledY + 45, 320, 20)) {
                VisualsMod.blockEspColorMode++;
                if (VisualsMod.blockEspColorMode > 4) VisualsMod.blockEspColorMode = 1;
            }
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 75, 340, 20)) {
                VisualsMod.espEnabled = !VisualsMod.espEnabled;
                espExpanded = !espExpanded;
            }
            if (espExpanded) {
                if (isHovered(mouseX, mouseY, contentX + 10, scrolledY + 100, 320, 20)) VisualsMod.espPlayers = !VisualsMod.espPlayers;
                if (isHovered(mouseX, mouseY, contentX + 10, scrolledY + 125, 320, 20)) VisualsMod.espMobs = !VisualsMod.espMobs;
                if (isHovered(mouseX, mouseY, contentX + 10, scrolledY + 150, 320, 20)) {
                    if (VisualsMod.espColor == 0xFF0000) VisualsMod.espColor = 0x00FF00;
                    else if (VisualsMod.espColor == 0x00FF00) VisualsMod.espColor = 0x0000FF;
                    else if (VisualsMod.espColor == 0x0000FF) VisualsMod.espColor = 0xFFFF00;
                    else VisualsMod.espColor = 0xFF0000;
                }
            }
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 180, 340, 20)) {
                VisualsMod.tracersEnabled = !VisualsMod.tracersEnabled;
                tracerExpanded = !tracerExpanded;
            }
            if (tracerExpanded) {
                if (isHovered(mouseX, mouseY, contentX + 10, scrolledY + 205, 320, 20)) VisualsMod.tracersPlayers = !VisualsMod.tracersPlayers;
                if (isHovered(mouseX, mouseY, contentX + 10, scrolledY + 230, 320, 20)) VisualsMod.tracersMobs = !VisualsMod.tracersMobs;
                if (isHovered(mouseX, mouseY, contentX + 10, scrolledY + 255, 320, 20)) {
                    if (VisualsMod.tracersColor == 0x00FFFF) VisualsMod.tracersColor = 0xFF00FF;
                    else if (VisualsMod.tracersColor == 0xFF00FF) VisualsMod.tracersColor = 0xFFFF00;
                    else VisualsMod.tracersColor = 0x00FFFF;
                }
            }
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 285, 340, 20)) VisualsMod.fullBrightEnabled = !VisualsMod.fullBrightEnabled;
        }
        // Player
        else if (currentTab == 3) {
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 20, 340, 20)) VisualsMod.triggerBotEnabled = !VisualsMod.triggerBotEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 50, 340, 20)) VisualsMod.velocityEnabled = !VisualsMod.velocityEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 80, 340, 20)) VisualsMod.autoArmorEnabled = !VisualsMod.autoArmorEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 110, 340, 20)) VisualsMod.autoEatEnabled = !VisualsMod.autoEatEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 140, 340, 20)) VisualsMod.legitStrafeEnabled = !VisualsMod.legitStrafeEnabled;
            if (isHovered(mouseX, mouseY, contentX, scrolledY + 170, 340, 20)) VisualsMod.invWalkEnabled = !VisualsMod.invWalkEnabled;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        
        if (isDraggingScroll) {
            int scrollBarHeight = visibleHeight;
            int maxScroll = Math.max(0, maxContentHeight - visibleHeight);
            
            if (maxScroll > 0) {
                float deltaY = mouseY - dragStartY;
                scrollOffset = dragStartScroll + (deltaY / (float)scrollBarHeight) * maxScroll;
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
