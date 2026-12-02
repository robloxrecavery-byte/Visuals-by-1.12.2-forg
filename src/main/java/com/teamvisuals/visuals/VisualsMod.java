package com.teamvisuals.visuals;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = "visuals", name = "Team Visuals", version = "1.0", acceptedMinecraftVersions = "[1.12.2]")
public class VisualsMod {
    
    public static boolean blueSkyEnabled = false;
    public static boolean targetHudEnabled = false;
    public static boolean tracersEnabled = false;
    
    // Флаг для приветственного экрана
    public static boolean showWelcomeScreen = true;

    @SideOnly(Side.CLIENT)
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new RenderEvents());
        MinecraftForge.EVENT_BUS.register(new KeybindEvents());
    }
  }
