package com.teamvisuals.visuals;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = "visuals", name = "Team Visuals", version = "0.4", acceptedMinecraftVersions = "[1.12.2]")
public class VisualsMod {
    
    // --- СТАРЫЕ ПЕРЕМЕННЫЕ ---
    public static int skyColorMode = 0; 
    public static boolean fullBrightEnabled = false;
    public static boolean noHurtCamEnabled = false;
    public static boolean noWeatherEnabled = false;
    public static boolean blockHighlightEnabled = false;
    public static boolean noRenderEnabled = false;
    public static boolean freeCamEnabled = false;

    public static boolean targetHudEnabled = false;
    public static int hudX = 10;
    public static int hudY = 10;

    public static boolean blockEspEnabled = false;
    public static int blockEspColorMode = 1;
    
    public static boolean espEnabled = false;
    public static boolean espPlayers = true;
    public static boolean espMobs = false;
    public static int espColor = 0xFF0000;

    public static boolean tracersEnabled = false;
    public static boolean tracersPlayers = true;
    public static boolean tracersMobs = false;
    public static int tracersColor = 0x00FFFF;

    public static boolean legitStrafeEnabled = false;
    public static boolean triggerBotEnabled = false;
    public static boolean autoArmorEnabled = false;
    public static boolean velocityEnabled = false;
    public static boolean autoEatEnabled = false;

    // --- НОВЫЕ ПЕРЕМЕННЫЕ (для Modules.java) ---
    public static boolean antiBotEnabled = false;
    public static boolean criticalsEnabled = false;
    public static boolean aimAssistEnabled = false;
    public static boolean aimbotEnabled = false;
    public static boolean killAuraEnabled = false;
    public static boolean flyEnabled = false;
    public static boolean speedEnabled = false;
    public static boolean noFallEnabled = false;
    public static boolean jesusEnabled = false;
    public static boolean waterJumpEnabled = false;
    public static boolean invWalkEnabled = false;
    public static boolean antiAimEnabled = false;

    // Экземпляр для доступа к настройкам Fly (режимы)
    public static Modules modules = new Modules();

    @SideOnly(Side.CLIENT)
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // Регистрация старых функций
        MinecraftForge.EVENT_BUS.register(new RenderEvents());
        MinecraftForge.EVENT_BUS.register(new KeybindEvents());
        MinecraftForge.EVENT_BUS.register(new BlockESP());
        MinecraftForge.EVENT_BUS.register(new LegitStrafe());
        MinecraftForge.EVENT_BUS.register(new ExtraRenderFeatures());
        MinecraftForge.EVENT_BUS.register(new TriggerBot());
        MinecraftForge.EVENT_BUS.register(new PlayerUtils());
        MinecraftForge.EVENT_BUS.register(new Tracers());
        MinecraftForge.EVENT_BUS.register(new ESP());
        MinecraftForge.EVENT_BUS.register(new AutoEat());
        
        // Регистрация новых модулей
        MinecraftForge.EVENT_BUS.register(modules);
    }
    }
