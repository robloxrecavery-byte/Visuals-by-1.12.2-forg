package com.teamvisuals.mixin;

import com.teamvisuals.Config;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NoRender: фиолетовая пелена портала. */
@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void tv$portal(CallbackInfo ci) {
        if (Config.on("noRender")) ci.cancel();
    }
}
