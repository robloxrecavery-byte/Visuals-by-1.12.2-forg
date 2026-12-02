package com.teamvisuals.visuals;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;

public class VisualsMenu extends GuiScreen {
    
    private int currentTab = 0; 
    private final String[] tabs = {"RENDER", "HUD", "PLAYER"};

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

        if (currentTab == 0) drawRenderTab(menuX + 20, menuY + 20, mouseX, mouseY);
        else if (currentTab == 1) drawHudTab(menuX + 20, menuY + 20, mouseX, mouseY);
        else if (currentTab == 2) drawPlayerTab(menuX + 20, menuY + 20, mouseX, mouseY);

        drawCenteredString(this.fontRenderer, "VK: vk.com/kriferteam | Топ ХВХ", centerX, menuY + menuHeight - 15, 0x00FFCC);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawRenderTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Visual Settings", x + 100, y, 0x00BFFF);
        drawSettingButton(x, y + 20, 200, "Sky Color: " + getSkyColorName(), VisualsMod.skyColorMode > 0, mouseX, mouseY);
        drawSettingButton(x, y + 50, 200, "Block ESP: " + (VisualsMod.blockEspEnabled ? "ON" : "OFF"), VisualsMod.blockEspEnabled, mouseX, mouseY);
        drawSettingButton(x, y + 80, 200, "ESP Color: " + getEspColorName(), true, mouseX, mouseY);
        drawSettingButton(x, y + 110, 200, "FullBright: " + (VisualsMod.fullBrightEnabled ? "ON" : "OFF"), VisualsMod.fullBrightEnabled, mouseX, mouseY);
        drawSettingButton(x, y + 140, 200, "NoHurtCam: " + (VisualsMod.noHurtCamEnabled ? "ON" : "OFF"), VisualsMod.noHurtCamEnabled, mouseX, mouseY);
        drawSettingButton(x, y + 170, 200, "NoWeather: " + (VisualsMod.noWeatherEnabled ? "ON" : "OFF"), VisualsMod.noWeatherEnabled, mouseX, mouseY);
        drawSettingButton(x, y + 200, 200, "Block Highlight: " + (VisualsMod.blockHighlightEnabled ? "ON" : "OFF"), VisualsMod.blockHighlightEnabled, mouseX, mouseY);
    }

    private void drawHudTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "HUD Settings", x + 100, y, 0x00BFFF);
        drawSettingButton(x, y + 20, 200, "Target HUD", VisualsMod.targetHudEnabled, mouseX, mouseY);
    }

    private void drawPlayerTab(int x, int y, int mouseX, int mouseY) {
        drawCenteredString(this.fontRenderer, "Player Settings", x + 100, y, 0x00BFFF);
        drawSettingButton(x, y + 20, 200, "Legit Strafe: " + (VisualsMod.legitStrafeEnabled ? "ON" : "OFF"), VisualsMod.legitStrafeEnabled, mouseX, mouseY);
    }

    private void drawSettingButton(int x, int y, int width, String text, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + 20;
        int bgColor = enabled ? (hovered ? 0xFF0099FF : 0xFF0055AA) : (hovered ? 0xFF444455 : 0xFF222233);
        
        Gui.drawRect(x, y, x + width, y + 20, bgColor);
        Gui.drawRect(x, y, x + width, y + 1, 0xFF00FFCC);
        Gui.drawRect(x, y + 19, x + width, y + 20, 0xFF00FFCC);
        
        this.fontRenderer.drawStringWithShadow(text, x + 5, y + 6, 0xFFFFFF);
    }

    private String getSkyColorName() {
        if (VisualsMod.skyColorMode == 1) return "BLUE";
        if (VisualsMod.skyColorMode == 2) return "LIGHT BLUE";
        if (VisualsMod.skyColorMode == 3) return "TURQUOISE";
        return "OFF";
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
        int tabWidth = menuWidth / tabs.length;

        for (int i = 0; i < tabs.length; i++) {
            int tabX = menuX + (i * tabWidth);
            if (mouseX >= tabX && mouseX <= tabX + tabWidth && mouseY >= menuY - 20 && mouseY <= menuY) {
                currentTab = i;
                return;
            }
        }

        if (currentTab == 0) {
            if (isHovered(mouseX, mouseY, menuX + 20, menuY + 40, 200, 20)) {
                VisualsMod.skyColorMode++;
                if (VisualsMod.skyColorMode > 3) VisualsMod.skyColorMode = 0;
            }
            if (isHovered(mouseX, mouseY, menuX + 20, menuY + 70, 200, 20)) {
                VisualsMod.blockEspEnabled = !VisualsMod.blockEspEnabled;
            }
            if (isHovered(mouseX, mouseY, menuX + 20, menuY + 100, 200, 20)) {
                VisualsMod.blockEspColorMode++;
                if (VisualsMod.blockEspColorMode > 4) VisualsMod.blockEspColorMode = 1;
            }
            if (isHovered(mouseX, mouseY, menuX + 20, menuY + 130, 200, 20)) {
                VisualsMod.fullBrightEnabled = !VisualsMod.fullBrightEnabled;
            }
            if (isHovered(mouseX, mouseY, menuX + 20, menuY + 160, 200, 20)) {
                VisualsMod.noHurtCamEnabled = !VisualsMod.noHurtCamEnabled;
            }
            if (isHovered(mouseX, mouseY, menuX + 20, menuY + 190, 200, 20)) {
                VisualsMod.noWeatherEnabled = !VisualsMod.noWeatherEnabled;
            }
            if (isHovered(mouseX, mouseY, menuX + 20, menuY + 220, 200, 20)) {
                VisualsMod.blockHighlightEnabled = !VisualsMod.blockHighlightEnabled;
            }
        } else if (currentTab == 1) {
            if (isHovered(mouseX, mouseY, menuX + 20, menuY + 40, 200, 20)) {
                VisualsMod.targetHudEnabled = !VisualsMod.targetHudEnabled;
            }
        } else if (currentTab == 2) {
            if (isHovered(mouseX, mouseY, menuX + 20, menuY + 40, 200, 20)) {
                VisualsMod.legitStrafeEnabled = !VisualsMod.legitStrafeEnabled;
            }
        }
    }

    private boolean isHovered(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
          }
