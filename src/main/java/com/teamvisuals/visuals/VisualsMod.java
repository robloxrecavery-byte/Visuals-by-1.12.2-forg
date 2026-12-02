package com.teamvisuals.visuals;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = "visuals", name = "Team Visuals", version = "1.0", acceptedMinecraftVersions = "[1.12.2]")
public class VisualsMod {
    
    public static int skyColorMode = 0; 
    public static boolean targetHudEnabled = false;
    public static boolean tracersEnabled = false;
    public static int hudX = 10;
    public static int hudY = 10;

    public static boolean blockEspEnabled = false;
    public static int blockEspColorMode = 1;
    public static boolean legitStrafeEnabled = false;

    // Новые функции
    public static boolean fullBrightEnabled = false;
    public static boolean noHurtCamEnabled = false;
    public static boolean noWeatherEnabled = false;
    public static boolean blockHighlightEnabled = false;

    @SideOnly(Side.CLIENT)
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new RenderEvents());
        MinecraftForge.EVENT_BUS.register(new KeybindEvents());
        MinecraftForge.EVENT_BUS.register(new BlockESP());
        MinecraftForge.EVENT_BUS.register(new LegitStrafe());
        MinecraftForge.EVENT_BUS.register(new ExtraRenderFeatures());
    }
}