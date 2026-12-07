package com.teamvisuals.mixin;

import com.teamvisuals.Config;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogMixin {
    @Inject(method = "computeFogColor", at = @At("RETURN"), cancellable = true)
    private void tv$fog(CallbackInfoReturnable<Vector4f> cir) {
        if (!Config.on("fog")) return;
        int c = Config.color("fogColor");
        cir.setReturnValue(new Vector4f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, cir.getReturnValue().w));
    }
}
