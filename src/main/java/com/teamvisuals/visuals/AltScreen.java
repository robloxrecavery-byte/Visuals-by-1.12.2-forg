package com.teamvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

/** Смена офлайн-ника, без паролей. */
public class AltScreen extends Screen {
    private final Screen parent;
    private EditBox box;
    private String status = "";

    public AltScreen(Screen parent) {
        super(Component.literal("Alt Manager"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        box = new EditBox(font, width / 2 - 100, height / 2 - 20, 200, 20, Component.literal("nick"));
        box.setMaxLength(16);
        box.setValue(minecraft.getUser().getName());
        addRenderableWidget(box);
        addRenderableWidget(Button.builder(Component.literal("Сменить ник"), b -> change()).bounds(width / 2 - 100, height / 2 + 8, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose()).bounds(width / 2 - 100, height / 2 + 32, 200, 20).build());
    }

    private void change() {
        String name = box.getValue().trim();
        if (!name.matches("[A-Za-z0-9_]{3,16}")) {
            status = "Ник: 3-16 латинских букв, цифр или _";
            return;
        }
        User user = new User(name, UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)),
                "0", Optional.empty(), Optional.empty());
        try {
            for (Field field : Minecraft.class.getDeclaredFields()) {
                if (field.getType() == User.class) {
                    field.setAccessible(true);
                    field.set(minecraft, user);
                    status = "Ник изменён: " + name;
                }
            }
        } catch (IllegalAccessException e) {
            status = "Не получилось сменить ник";
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Draw.center(g, "Alt Manager (offline)", width / 2, height / 2 - 40, 0xFFFFFFFF);
        Draw.center(g, status, width / 2, height / 2 + 58, 0xFFAAAAAA);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
