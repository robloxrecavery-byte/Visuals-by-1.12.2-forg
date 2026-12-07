package com.teamvisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;

/** Своё главное меню. */
public class TitleMenu extends Screen {

    public TitleMenu() { super(Component.literal("Team Visuals")); }

    private void button(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 20;
        button("Singleplayer", x, y, 200, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        button("Multiplayer", x, y + 24, 200, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        button("Options", x, y + 48, 98, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        button("Quit", x + 102, y + 48, 98, () -> minecraft.stop());
        button("Alt Manager", width - 105, 5, 100, () -> minecraft.setScreen(new AltScreen(this)));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Draw.image(g, Draw.id("textures/gui/" + ((System.currentTimeMillis() / 8000) % 2 == 0 ? "bg1" : "bg2") + ".png"), 0, 0, width, height);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        String title = "TEAMVISUALS";
        float scale = Math.min(4f, (width - 40f) / font.width("§l" + title));
        g.pose().pushMatrix();
        g.pose().translate(width / 2f - font.width("§l" + title) * scale / 2f, height / 2f - 70);
        g.pose().scale(scale, scale);
        Draw.gradient(g, title, 0, 0, 0);
        g.pose().popMatrix();
        Draw.text(g, "Team Visuals 2.0", 4, height - 12, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
