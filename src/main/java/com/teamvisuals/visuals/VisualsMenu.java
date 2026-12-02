package com.teamvisuals.visuals;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;

public class VisualsMenu extends GuiScreen {
    
    private int currentTab = 0; 
    private final String[] tabs = {"RENDER", "HUD", "PLAYER"};
    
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

        Gui.drawRect(menuX, menuY, menuX + menuWidth, menuY + menuHeight, 0xEE0A0A14);
        
        int tabWidth = menuWidth / tabs.length;
        for (int i = 0; i < tabs.length; i++) {
            int tabX = menuX + (i * tabWidth);
            boolean isHovered = mouseX >= tabX && mouseX <= tabX + tabWidth && mouseY >= menuY - 20 && mouseY <= menuY;
            int tabColor = (currentTab == i) ? 0xFF00BFFF : (isHovered ? 0xFF0055AA : 0xFF111122);
            Gui.drawRect(tabX, menuY - 20, tabX + tabWidth - 2, menuY, tabColor);
            this.drawCenteredString(this.fontRenderer, tabs[i], tabX + tabWidth / 2, menuY - 15, 0xFFFFFF);
        }

        int contentX = menuX + 20;
        int contentY = menuY + 20;
        
        if (currentTab == 0) drawRenderTab(contentX, contentY, mouseX, mouseY);
        else if (currentTab == 1) drawHudTab(contentX, contentY, mouseX, mouseY);
        else if (currentTab == 2) drawPlayerTab(contentX, contentY, mouseX, mouseY);

        drawCenteredString(this.fontRenderer, "VK: vk.com/kriferteam | Топ ХВХ", centerX, menuY + menuHeight - 15, 0x00FFCC);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawRenderTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Visual Settings", x + 200, y, 0x00BFFF);
        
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
        drawCenteredString(this.fontRenderer, "HUD Settings", x + 200, y, 0x00BFFF);
        drawHeaderButton(x, y + 20, "Target HUD: " + (VisualsMod.targetHudEnabled ? "ON" : "OFF"), VisualsMod.targetHudEnabled, mouseX, mouseY);
    }

    private void drawPlayerTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Player Settings", x + 200, y, 0x00BFFF);
        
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
        boolean hovered = mouseX >= x && mouseX <= x + 400 && mouseY >= y && mouseY <= y + 20;
        int bgColor = enabled ? (hovered ? 0xFF0099FF : 0xFF0055AA) : (hovered ? 0xFF444455 : 0xFF222233);
        Gui.drawRect(x, y, x + 400, y + 20, bgColor);
        this.fontRenderer.drawStringWithShadow(text, x + 5, y + 6, 0xFFFFFF);
    }

    private void drawSettingButton(int x, int y, String text, int color, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + 380 && mouseY >= y && mouseY <= y + 20;
        int bgColor = hovered ? 0xFF333344 : 0xFF1A1A22;
        Gui.drawRect(x, y, x + 380, y + 20, bgColor);
        Gui.drawRect(x, y, x + 380, y + 1, color);
        this.fontRenderer.drawStringWithShadow(text, x + 5, y + 6, 0xAAAAAA);
    }

    private String getEspColorName() {
        if (VisualsMod.blockEspColorMode == 1) return "BLUE";
        if (VisualsMod.blockEspColorMode == 2) return "TURQUOISE";
        if (VisualsMod.blockEspColorMode == 3) return "RED";
        if (VisualsMod.blockEspColorMode == 4) return "WHITE";
        return "UNKNOWN";
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int menuWidth = 500;
        int menuHeight = 300;
        int menuX = centerX - menuWidth / 2;
        int menuY = centerY - menuHeight / 2;
        int contentX = menuX + 20;
        int contentY = menuY + 20;
        int tabWidth = menuWidth / tabs.length;

        for (int i = 0; i < tabs.length; i++) {
            int tabX = menuX + (i * tabWidth);
            if (mouseX >= tabX && mouseX <= tabX + tabWidth && mouseY >= menuY - 20 && mouseY <= menuY) {
                currentTab = i;
                return;
            }
        }

        if (currentTab == 0) {
            if (isHovered(mouseX, mouseY, contentX, contentY + 20, 400, 20)) {
                VisualsMod.blockEspEnabled = !VisualsMod.blockEspEnabled;
                blockEspExpanded = !blockEspExpanded;
            }
            if (blockEspExpanded && isHovered(mouseX, mouseY, contentX + 10, contentY + 45, 380, 20)) {
                VisualsMod.blockEspColorMode++;
                if (VisualsMod.blockEspColorMode > 4) VisualsMod.blockEspColorMode = 1;
            }

            if (isHovered(mouseX, mouseY, contentX, contentY + 75, 400, 20)) {
                VisualsMod.espEnabled = !VisualsMod.espEnabled;
                espExpanded = !espExpanded;
            }
            if (espExpanded) {
                if (isHovered(mouseX, mouseY, contentX + 10, contentY + 100, 380, 20)) VisualsMod.espPlayers = !VisualsMod.espPlayers;
                if (isHovered(mouseX, mouseY, contentX + 10, contentY + 125, 380, 20)) VisualsMod.espMobs = !VisualsMod.espMobs;
            }

            if (isHovered(mouseX, mouseY, contentX, contentY + 155, 400, 20)) {
                VisualsMod.tracersEnabled = !VisualsMod.tracersEnabled;
                tracerExpanded = !tracerExpanded;
            }
            if (tracerExpanded) {
                if (isHovered(mouseX, mouseY, contentX + 10, contentY + 180, 380, 20)) VisualsMod.tracersPlayers = !VisualsMod.tracersPlayers;
                if (isHovered(mouseX, mouseY, contentX + 10, contentY + 205, 380, 20)) VisualsMod.tracersMobs = !VisualsMod.tracersMobs;
            }

            if (isHovered(mouseX, mouseY, contentX, contentY + 240, 400, 20)) VisualsMod.fullBrightEnabled = !VisualsMod.fullBrightEnabled;
        } 
        else if (currentTab == 1) {
            if (isHovered(mouseX, mouseY, contentX, contentY + 20, 400, 20)) VisualsMod.targetHudEnabled = !VisualsMod.targetHudEnabled;
        } 
        else if (currentTab == 2) {
            if (isHovered(mouseX, mouseY, contentX, contentY + 20, 400, 20)) {
                VisualsMod.triggerBotEnabled = !VisualsMod.triggerBotEnabled;
                triggerBotExpanded = !triggerBotExpanded;
            }

            if (isHovered(mouseX, mouseY, contentX, contentY + 80, 400, 20)) {
                VisualsMod.velocityEnabled = !VisualsMod.velocityEnabled;
                velocityExpanded = !velocityExpanded;
            }

            if (isHovered(mouseX, mouseY, contentX, contentY + 140, 400, 20)) VisualsMod.autoArmorEnabled = !VisualsMod.autoArmorEnabled;
            if (isHovered(mouseX, mouseY, contentX, contentY + 170, 400, 20)) VisualsMod.legitStrafeEnabled = !VisualsMod.legitStrafeEnabled;
        }
    }

    private boolean isHovered(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}