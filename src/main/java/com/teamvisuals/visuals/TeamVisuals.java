package com.teamvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.lwjgl.glfw.GLFW;

public class TeamVisuals implements ClientModInitializer {

    private static KeyMapping menuKey;
    private boolean nightVision = false;
    private int takeDelay = 0;

    @Override
    public void onInitializeClient() {
        Config.load();
        Music.folder();

        KeyMapping.Category category = KeyMapping.Category.register(Draw.id("main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.teamvisuals.menu", GLFW.GLFW_KEY_P, category));

        // Катаны и цвет чар - встроенные ресурспаки
        FabricLoader.getInstance().getModContainer("teamvisuals").ifPresent(mod -> {
            for (String name : new String[]{"red", "blue", "sakura", "void", "gold"}) {
                ResourceManagerHelper.registerBuiltinResourcePack(Draw.id("katana_" + name), mod,
                        Component.literal("TV Katana " + name), ResourcePackActivationType.NORMAL);
            }
            for (String name : new String[]{"red", "green", "blue", "gold", "white"}) {
                ResourceManagerHelper.registerBuiltinResourcePack(Draw.id("glint_" + name), mod,
                        Component.literal("TV Enchant " + name), ResourcePackActivationType.NORMAL);
            }
        });

        HudElementRegistry.addLast(Draw.id("hud"), (g, delta) -> Hud.render(g, delta.getGameTimeDeltaPartialTick(true)));
        HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, old -> (g, delta) -> {
            if (Config.on("hotbar")) Hud.hotbar(g);
            else old.render(g, delta);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, old -> (g, delta) -> {
            if (Config.on("crosshair")) Hud.crosshair(g);
            else old.render(g, delta);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, old -> (g, delta) -> {
            if (!Config.on("scoreboard")) old.render(g, delta);
        });

        Effects.register();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof ChatScreen) {
                ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> Hud.chatOverlay(g, s.width, s.height, mx, my));
            }
            if (screen instanceof InventoryScreen) {
                ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> {
                    if (!Config.on("invColor")) return;
                    int x = s.width / 2 - 88, y = s.height / 2 - 83;
                    Draw.round(g, x - 3, y - 3, 182, 172, 8, ((Config.get("hudAlpha") * 85 / 100) << 24) | Config.color("hudColor"));
                    g.fill(x + 4, y - 4, x + 172, y - 2, Config.argb("accentColor"));
                });
            }
        });

        // Друзей нельзя случайно ударить; частицы удара
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (!level.isClientSide()) return InteractionResult.PASS;
            if (entity instanceof Player && Config.FRIENDS.contains(entity.getName().getString().toLowerCase())) {
                return InteractionResult.FAIL;
            }
            Effects.hit(entity);
            return InteractionResult.PASS;
        });

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!message.startsWith(".binde")) return true;
            friends(message.trim().split("\\s+"));
            return false;
        });
    }

    private static void friends(String[] args) {
        if (args.length == 3 && args[1].equalsIgnoreCase("friend")) {
            String name = args[2].toLowerCase();
            if (!Config.FRIENDS.contains(name)) Config.FRIENDS.add(name);
            say(args[2] + " теперь друг");
        } else if (args.length == 3 && args[1].equalsIgnoreCase("unfriend")) {
            Config.FRIENDS.remove(args[2].toLowerCase());
            say(args[2] + " удалён из друзей");
        } else if (args.length == 2 && args[1].equalsIgnoreCase("list")) {
            say("Друзья: " + String.join(", ", Config.FRIENDS));
        } else {
            say(".binde friend <ник> | .binde unfriend <ник> | .binde list");
        }
        Config.save();
    }

    public static void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.displayClientMessage(Component.literal("[TV] " + text), false);
    }

    /** NoRender убирает искажение портала настройкой игры и возвращает прежнее значение при выключении */
    private static void distortion(Minecraft mc) {
        int saved = Config.get("distortion");
        if (Config.on("noRender")) {
            if (saved < 0) {
                Config.set("distortion", (int) Math.round(mc.options.screenEffectScale().get() * 100));
                mc.options.screenEffectScale().set(0.0);
            }
        } else if (saved >= 0) {
            mc.options.screenEffectScale().set(saved / 100.0);
            Config.set("distortion", -1);
        }
    }

    private void tick(Minecraft mc) {
        if (mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new TitleMenu());
        while (menuKey.consumeClick()) mc.setScreen(new MenuScreen());
        Music.tick();
        if (mc.player == null || mc.level == null) {
            nightVision = false;
            return;
        }
        Effects.tick(mc);
        distortion(mc);

        // FullBright: клиентское ночное зрение
        if (Config.on("fullBright")) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, false, false, false));
            nightVision = true;
        } else if (nightVision) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            nightVision = false;
        }

        // Сбор сундука: только своя одиночная игра, не открытая по сети
        if (!Config.on("takeAll") || !mc.hasSingleplayerServer() || mc.getSingleplayerServer() == null
                || mc.getSingleplayerServer().isPublished()) return;
        if (!(mc.screen instanceof ContainerScreen) && !(mc.screen instanceof ShulkerBoxScreen)) return;
        if (++takeDelay < 3) return;
        takeDelay = 0;
        AbstractContainerMenu menu = mc.player.containerMenu;
        for (int i = 0; i < menu.slots.size() - 36; i++) {
            if (menu.slots.get(i).hasItem()) {
                mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, ClickType.QUICK_MOVE, mc.player);
                return;
            }
        }
    }
}
