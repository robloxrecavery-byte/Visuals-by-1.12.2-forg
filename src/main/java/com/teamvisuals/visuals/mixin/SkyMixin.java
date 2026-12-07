package com.teamvisuals.mixin;

import com.teamvisuals.Config;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void tv$sky(ClientLevel level, float partial, Camera camera, SkyRenderState state, CallbackInfo ci) {
        if (Config.on("skyMix") && Config.get("skyMixMode") == 0) {
            double time = (System.currentTimeMillis() % 100000L) / 1000.0 * Config.get("skyMixSpeed") * 0.5;
            int c = Config.lerp(Config.color("skyColor"), Config.color("skyColor2"), (Math.sin(time) + 1) / 2);
            state.skyColor = 0xFF000000 | c;
        } else if (Config.on("sky")) {
            state.skyColor = Config.argb("skyColor");
        }
    }
}
