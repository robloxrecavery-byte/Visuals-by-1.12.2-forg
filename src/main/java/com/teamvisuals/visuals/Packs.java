package com.teamvisuals;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Катана и цвет чар из меню: включаем нужные ресурспаки и перезагружаем ресурсы. */
public final class Packs {
    private static final String[] KATANAS = {"red", "blue", "sakura", "void", "gold"};
    private static final String GLINT_FOLDER = "TeamVisualsGlint";

    /** Вызывается при закрытии меню; ничего не делает, если настройки не менялись */
    public static void apply() {
        int state = 1;
        for (String key : new String[]{"katana", "katanaStyle", "glint", "glintColor", "glintPower", "glintStatic"}) {
            state = state * 101 + Config.get(key);
        }
        if (!Config.on("katana") && !Config.on("glint") && Config.get("packState") == 0) return;
        if (state == Config.get("packState")) return;
        try {
            if (Config.on("glint")) writeGlint();
        } catch (IOException e) {
            TeamVisuals.say("Не получилось сделать пак зачарования: " + e.getMessage());
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        PackRepository repository = mc.getResourcePackRepository();
        repository.reload();
        List<String> selected = new ArrayList<>(repository.getSelectedIds());
        selected.removeIf(id -> id.startsWith("teamvisuals:") || id.equals("file/" + GLINT_FOLDER));
        if (Config.on("katana")) selected.add("teamvisuals:katana_" + KATANAS[Math.floorMod(Config.get("katanaStyle"), KATANAS.length)]);
        if (Config.on("glint")) selected.add("file/" + GLINT_FOLDER);
        repository.setSelected(selected);
        Config.set("packState", state);
        mc.options.updateResourcePacks(repository);
        mc.reloadResourcePacks(); // на случай, если поменялся только цвет внутри того же пака
    }

    private static void writeGlint() throws IOException {
        Path pack = FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(GLINT_FOLDER);
        Path misc = pack.resolve("assets/minecraft/textures/misc");
        Files.createDirectories(misc);
        Files.writeString(pack.resolve("pack.mcmeta"),
                "{\"pack\":{\"min_format\":75,\"max_format\":75,\"description\":\"Team Visuals enchant color\"}}", StandardCharsets.UTF_8);
        int rgb = Config.color("glintColor");
        float power = Config.get("glintPower") / 100f;
        int size = 64;
        try (NativeImage image = new NativeImage(size, size, false)) {
            double step = Math.PI * 2 / size;
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    double wave = Math.max(0, Math.sin((2 * x + y) * step)), small = Math.max(0, Math.sin((x - 3 * y) * step));
                    double light = (Config.on("glintStatic") ? 1.0 : Math.min(1.0, 0.45 + wave * 0.55 + small * 0.3)) * power;
                    int r = (int) (((rgb >> 16) & 255) * light), g = (int) (((rgb >> 8) & 255) * light), b = (int) ((rgb & 255) * light);
                    image.setPixel(x, y, 0xFF000000 | (r << 16) | (g << 8) | b);
                }
            }
            image.writeToFile(misc.resolve("enchanted_glint_item.png"));
            image.writeToFile(misc.resolve("enchanted_glint_armor.png"));
        }
    }
}
