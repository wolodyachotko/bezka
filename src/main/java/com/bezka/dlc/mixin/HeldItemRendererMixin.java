package com.bezka.dlc.mixin;

import com.bezka.dlc.BezkaDLC;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void bezka$animate(AbstractClientPlayerEntity player, float tickDelta, float pitch,
            Hand hand, float swingProgress, ItemStack item, float equipProgress,
            MatrixStack matrix, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        BezkaDLC cfg = BezkaDLC.INSTANCE;
        if (!cfg.swingAnimation || hand != Hand.MAIN_HAND || item.isEmpty()) return;
        if (cfg.onlySwing && swingProgress <= 0.0f) return;
        int side = player.getMainArm() == Arm.RIGHT ? 1 : -1;
        // 20 is the upper bound of the user-configurable swing SPEED slider.
        float progress = MathHelper.clamp(swingProgress * cfg.swingSpeed, 0.0f, 1.0f);
        float sin1 = MathHelper.sin(progress * progress * (float) Math.PI);
        float sin2 = MathHelper.sin(MathHelper.sqrt(progress) * (float) Math.PI);
        float sinSmooth = MathHelper.sin(progress * (float) Math.PI) * 0.5f;
        float strength = cfg.swingStrength;
        switch (cfg.swingType) {
            case "Twist" -> {
                matrix.translate(side * 0.56f, -0.36f, -0.72f);
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(80 * side));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * -90 * strength));
                matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((sin1 - sin2) * 60 * side * strength));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-30));
                matrix.translate(0, -0.1f, 0.05f);
            }
            case "Swipe" -> {
                matrix.translate(0.56f * side, -0.32f, -0.72f);
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(70 * side));
                matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-20 * side));
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(sin2 * sin1 * -5 * strength));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * sin1 * -120 * strength));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-70));
            }
            case "Down" -> {
                matrix.translate(side * 0.56f, -0.32f, -0.72f);
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(76 * side));
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(sin2 * -5 * strength));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * -160 * strength - 80));
            }
            case "Smooth" -> {
                matrix.translate(side * 0.56f, -0.42f, -0.72f);
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (45 - sin1 * 20 * strength)));
                matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * sin2 * -20 * strength));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * -80 * strength));
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45));
                matrix.translate(0, -0.1f, 0);
            }
            case "Smooth 2" -> {
                matrix.translate(side * 0.56f, -0.42f, -0.72f);
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * -80 * strength));
                matrix.translate(0, -0.1f, 0);
            }
            case "Power" -> {
                matrix.translate(side * 0.56f, -0.32f, -0.72f);
                matrix.translate(-sinSmooth * sinSmooth * sin1 * side * strength, 0, 0);
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(61 * side));
                matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sin2 * strength));
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(sin2 * sin1 * -5 * strength));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * sin1 * -30 * strength - 60));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sinSmooth * -60 * strength));
            }
            case "Feast" -> {
                matrix.translate(side * 0.56f, -0.32f, -0.72f);
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(30 * side + sin2 * 75 * side * strength + 30 * side));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * -45 * strength - 80));
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(35 * side));
            }
            case "Slash" -> {
                matrix.translate(side * 0.56f, -0.32f, -0.72f);
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(70 * side));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * -40 * strength + sin2 * sin1 * -130 * strength));
                matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sin1 * -15 * side * strength));
                matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60));
            }
            default -> { /* Vanilla animation */ }
        }
    }
}
