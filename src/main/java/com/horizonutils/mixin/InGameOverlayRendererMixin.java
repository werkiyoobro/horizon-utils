package com.horizonutils.mixin;

import com.horizonutils.PvpConfig;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low Fire и Low Totem (анимация всплывающего тотема). */
@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    // Low Fire: 0 — не рисовать огонь, 1 — уменьшить и опустить вниз экрана
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void horizon$lowFireHead(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                            Sprite sprite, CallbackInfo ci) {
        int mode = PvpConfig.getLowFire();
        if (mode == 0) {
            ci.cancel();
        } else if (mode == 1) {
            matrices.push();
            matrices.translate(0.0F, -0.25F, 0.0F);
            matrices.scale(1.0F, 0.5F, 1.0F);
        }
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void horizon$lowFireReturn(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                              Sprite sprite, CallbackInfo ci) {
        if (PvpConfig.getLowFire() == 1) {
            matrices.pop();
        }
    }

    // Low Totem: опустить анимацию тотема ниже
    @Redirect(method = "renderFloatingItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V"))
    private void horizon$lowTotemTranslate(MatrixStack matrices, float x, float y, float z) {
        if (PvpConfig.isLowTotem()) {
            y -= 18.0F;
        }
        matrices.translate(x, y, z);
    }

    // Low Totem: уменьшить анимацию тотема (ванильный масштаб 0.8 -> ~0.44)
    @Redirect(method = "renderFloatingItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"))
    private void horizon$lowTotemScale(MatrixStack matrices, float x, float y, float z) {
        float factor = PvpConfig.isLowTotem() ? 0.55F : 1.0F;
        matrices.scale(x * factor, y * factor, z * factor);
    }
}
