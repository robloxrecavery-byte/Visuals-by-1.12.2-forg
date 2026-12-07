package com.teamvisuals.mixin;

import com.teamvisuals.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Формат экрана и отключение тряски при уроне. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void tv$aspect(CallbackInfoReturnable<Matrix4f> cir) {
        float[] ratios = {0f, 4f / 3f, 5f / 4f, 16f / 10f, 1f};
        int mode = Config.get("aspect");
        if (mode <= 0 || mode >= ratios.length) return;
        Minecraft mc = Minecraft.getInstance();
        float real = mc.getWindow().getGuiScaledWidth() / (float) mc.getWindow().getGuiScaledHeight();
        cir.setReturnValue(new Matrix4f().scaling(real / ratios[mode], 1f, 1f).mul(cir.getReturnValue()));
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void tv$hurt(CallbackInfo ci) {
        if (Config.on("noRender")) ci.cancel();
    }
}
