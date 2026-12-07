package com.teamvisuals.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.teamvisuals.Config;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;

/** Положение предмета в руке и анимации взмаха. */
@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @WrapMethod(method = "renderArmWithItem")
    private void tv$hand(AbstractClientPlayer player, float partial, float pitch, InteractionHand hand, float swing,
                         ItemStack item, float equip, PoseStack pose, SubmitNodeCollector collector, int light,
                         Operation<Void> original) {
        boolean custom = Config.on("handCustom");
        int mode = Config.get("swingAnim");
        // пустую руку и карту оставляем как в обычной игре
        if ((!custom && mode == 0) || item.isEmpty() || item.is(Items.FILLED_MAP)) {
            original.call(player, partial, pitch, hand, swing, item, equip, pose, collector, light);
            return;
        }
        boolean main = hand == InteractionHand.MAIN_HAND;
        int side = main ? 1 : -1;
        pose.pushPose();
        if (custom) {
            pose.translate(side * Config.get("handX") * 0.05f, Config.get("handY") * 0.05f, Config.get("handZ") * 0.05f);
        }
        float x = side * 0.56f, y = -0.52f, z = -0.72f;
        pose.translate(x, y, z);
        if (custom) {
            float scale = Config.get("handScale") / 100f;
            pose.scale(scale, scale, scale);
            pose.mulPose(Axis.ZP.rotationDegrees(side * Config.get("tiltZ")));
        }
        float used = swing;
        if (mode != 0 && main) {
            float f = (float) Math.sin(Math.sqrt(swing) * Math.PI);
            if (mode == 1) { // Swipe
                pose.mulPose(Axis.YP.rotationDegrees(-35.0f * f * side));
                pose.mulPose(Axis.ZP.rotationDegrees(20.0f * f * side));
                pose.mulPose(Axis.XP.rotationDegrees(-80.0f * f));
            } else { // Slant
                pose.translate(-0.25f * f * side, -0.08f * f, 0.0f);
                pose.mulPose(Axis.ZP.rotationDegrees(55.0f * f * side));
                pose.mulPose(Axis.YP.rotationDegrees(25.0f * f * side));
                pose.mulPose(Axis.XP.rotationDegrees(-65.0f * f));
            }
            used = 0.0f; // стандартный взмах выключаем
        }
        pose.translate(-x, -y, -z);
        original.call(player, partial, pitch, hand, used, item, equip, pose, collector, light);
        pose.popPose();
    }
}
