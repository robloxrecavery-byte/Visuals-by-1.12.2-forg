package com.teamvisuals.visuals;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;

public class VisualsMenu extends GuiScreen {
    
    // Больше не нужно currentTab, так как все колонки видны сразу
    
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
        
        // Центр экрана
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // Рисуем 3 колонки
        int startX = centerX - 240; // Сдвиг влево, чтобы 3 колонки влезли
        int startY = centerY - 150;
        int colWidth = 150;
        int colSpacing = 160;

        // Колонка 1: RENDER
        drawColumn(startX, startY, colWidth, "RENDER", 0xFF00BFFF);
        int rx = startX + 5;
        int ry = startY + 20;
        
        drawButton(rx, ry, colWidth - 10, "Block ESP: " + (VisualsMod.blockEspEnabled ? "ON" : "OFF"), VisualsMod.blockEspEnabled, mouseX, mouseY);
        if (blockEspExpanded) {
            drawSubButton(rx + 5, ry + 25, colWidth - 20, "Color: " + getEspColorName(), mouseX, mouseY);
            ry += 20;
        }
        ry += 30;

        drawButton(rx, ry, colWidth - 10, "Player ESP: " + (VisualsMod.espEnabled ? "ON" : "OFF"), VisualsMod.espEnabled, mouseX, mouseY);
        if (espExpanded) {
            drawSubButton(rx + 5, ry + 25, colWidth - 20, "Players: " + (VisualsMod.espPlayers ? "ON" : "OFF"), mouseX, mouseY);
            drawSubButton(rx + 5, ry + 50, colWidth - 20, "Mobs: " + (VisualsMod.espMobs ? "ON" : "OFF"), mouseX, mouseY);
            ry += 40;
        }
        ry += 30;

        drawButton(rx, ry, colWidth - 10, "Tracers: " + (VisualsMod.tracersEnabled ? "ON" : "OFF"), VisualsMod.tracersEnabled, mouseX, mouseY);
        if (tracerExpanded) {
            drawSubButton(rx + 5, ry + 25, colWidth - 20, "Players: " + (VisualsMod.tracersPlayers ? "ON" : "OFF"), mouseX, mouseY);
            drawSubButton(rx + 5, ry + 50, colWidth - 20, "Mobs: " + (VisualsMod.tracersMobs ? "ON" : "OFF"), mouseX, mouseY);
            ry += 40;
        }
        ry += 30;
        
        drawButton(rx, ry, colWidth - 10, "FullBright: " + (VisualsMod.fullBrightEnabled ? "ON" : "OFF"), VisualsMod.fullBrightEnabled, mouseX, mouseY);

        // Колонка 2: HUD
        int hx = startX + colSpacing;
        drawColumn(hx, startY, colWidth, "HUD", 0xFF00BFFF);
        drawButton(hx + 5, startY + 20, colWidth - 10, "Target HUD: " + (VisualsMod.targetHudEnabled ? "ON" : "OFF"), VisualsMod.targetHudEnabled, mouseX, mouseY);

        // Колонка 3: PLAYER
        int px = startX + colSpacing * 2;
        drawColumn(px, startY, colWidth, "PLAYER", 0xFF00BFFF);
        int py = startY + 20;
        
        drawButton(px + 5, py, colWidth - 10, "TriggerBot: " + (VisualsMod.triggerBotEnabled ? "ON" : "OFF"), VisualsMod.triggerBotEnabled, mouseX, mouseY);
        if (triggerBotExpanded) {
            drawSubButton(px + 10, py + 25, colWidth - 20, "Mode: Crit Only", mouseX, mouseY);
            py += 20;
        }
        py += 30;

        drawButton(px + 5, py, colWidth - 10, "Velocity: " + (VisualsMod.velocityEnabled ? "ON" : "OFF"), VisualsMod.velocityEnabled, mouseX, mouseY);
        if (velocityExpanded) {
            drawSubButton(px + 10, py + 25, colWidth - 20, "Horizontal: 0.0", mouseX, mouseY);
            py += 20;
        }
        py += 30;

        drawButton(px + 5, py, colWidth - 10, "Auto Armor: " + (VisualsMod.autoArmorEnabled ? "ON" : "OFF"), VisualsMod.autoArmorEnabled, mouseX, mouseY);
        py += 30;
        drawButton(px + 5, py, colWidth - 10, "Legit Strafe: " + (VisualsMod.legitStrafeEnabled ? "ON" : "OFF"), VisualsMod.legitStrafeEnabled, mouseX, mouseY);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawColumn(int x, int y, int width, String title, int headerColor) {
        Gui.drawRect(x, y, x + width, y + 280, 0xEE0A0A14);
        Gui.drawRect(x, y, x + width, y + 15, headerColor);
        this.fontRenderer.drawStringWithShadow(title, x + 5, y + 4, 0xFFFFFF);
    }

    private void drawButton(int x, int y, int width, String text, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY, x, y, width, 20);
        int bgColor = enabled ? (hovered ? 0xFF0099FF : 0xFF0055AA) : (hovered ? 0xFF444455 : 0xFF222233);
        Gui.drawRect(x, y, x + width, y + 20, bgColor);
        this.fontRenderer.drawStringWithShadow(text, x + 5, y + 6, 0xFFFFFF);
    }

    private void drawSubButton(int x, int y, int width, String text, int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY, x, y, width, 20);
        int bgColor = hovered ? 0xFF333344 : 0xFF1A1A22;
        Gui.drawRect(x, y, x + width, y + 20, bgColor);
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
        int startX = centerX - 240;
        int startY = centerY - 150;
        int colWidth = 150;
        int colSpacing = 160;

        // --- Клики по колонке RENDER ---
        int rx = startX + 5;
        int ry = startY + 20;
        if (isHovered(mouseX, mouseY, rx, ry, colWidth - 10, 20)) {
            VisualsMod.blockEspEnabled = !VisualsMod.blockEspEnabled;
            blockEspExpanded = !blockEspExpanded;
        }
        if (blockEspExpanded && isHovered(mouseX, mouseY, rx + 5, ry + 25, colWidth - 20, 20)) {
            VisualsMod.blockEspColorMode++;
            if (VisualsMod.blockEspColorMode > 4) VisualsMod.blockEspColorMode = 1;
        }
        ry += (blockEspExpanded ? 50 : 30);

        if (isHovered(mouseX, mouseY, rx, ry, colWidth - 10, 20)) {
            VisualsMod.espEnabled = !VisualsMod.espEnabled;
            espExpanded = !espExpanded;
        }
        if (espExpanded) {
            if (isHovered(mouseX, mouseY, rx + 5, ry + 25, colWidth - 20, 20)) VisualsMod.espPlayers = !VisualsMod.espPlayers;
            if (isHovered(mouseX, mouseY, rx + 5, ry + 50, colWidth - 20, 20)) VisualsMod.espMobs = !VisualsMod.espMobs;
        }
        ry += (espExpanded ? 70 : 30);

        if (isHovered(mouseX, mouseY, rx, ry, colWidth - 10, 20)) {
            VisualsMod.tracersEnabled = !VisualsMod.tracersEnabled;
            tracerExpanded = !tracerExpanded;
        }
        if (tracerExpanded) {
            if (isHovered(mouseX, mouseY, rx + 5, ry + 25, colWidth - 20, 20)) VisualsMod.tracersPlayers = !VisualsMod.tracersPlayers;
            if (isHovered(mouseX, mouseY, rx + 5, ry + 50, colWidth - 20, 20)) VisualsMod.tracersMobs = !VisualsMod.tracersMobs;
        }
        ry += (tracerExpanded ? 70 : 30);
        
        if (isHovered(mouseX, mouseY, rx, ry, colWidth - 10, 20)) VisualsMod.fullBrightEnabled = !VisualsMod.fullBrightEnabled;

        // --- Клики по колонке HUD ---
        int hx = startX + colSpacing;
        if (isHovered(mouseX, mouseY, hx + 5, startY + 20, colWidth - 10, 20)) VisualsMod.targetHudEnabled = !VisualsMod.targetHudEnabled;

        // --- Клики по колонке PLAYER ---
        int px = startX + colSpacing * 2;
        int py = startY + 20;
        
        if (isHovered(mouseX, mouseY, px + 5, py, colWidth - 10, 20)) {
            VisualsMod.triggerBotEnabled = !VisualsMod.triggerBotEnabled;
            triggerBotExpanded = !triggerBotExpanded;
        }
        py += (triggerBotExpanded ? 50 : 30);

        if (isHovered(mouseX, mouseY, px + 5, py, colWidth - 10, 20)) {
            VisualsMod.velocityEnabled = !VisualsMod.velocityEnabled;
            velocityExpanded = !velocityExpanded;
        }
        py += (velocityExpanded ? 50 : 30);

        if (isHovered(mouseX, mouseY, px + 5, py, colWidth - 10, 20)) VisualsMod.autoArmorEnabled = !VisualsMod.autoArmorEnabled;
        py += 30;
        if (isHovered(mouseX, mouseY, px + 5, py, colWidth - 10, 20)) VisualsMod.legitStrafeEnabled = !VisualsMod.legitStrafeEnabled;
    }

    private boolean isHovered(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
                          }
