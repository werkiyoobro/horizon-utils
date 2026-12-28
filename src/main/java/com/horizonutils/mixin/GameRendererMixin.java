package com.horizonutils.mixin;

import com.horizonutils.PvpConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Static FOV (фиксированный FOV из настроек) и HurtCam (сила тряски камеры). */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow
    public abstract boolean isRenderingPanorama();

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void horizon$staticFov(Camera camera, float tickDelta, boolean changingFov,
                                   CallbackInfoReturnable<Float> cir) {
        if (!PvpConfig.isStaticFov() || !changingFov) return;
        if (this.isRenderingPanorama()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        cir.setReturnValue((float) client.options.getFov().getValue());
    }

    // В tiltViewWhenHurt единственное обращение к SimpleOption.getValue() —
    // это настройка Damage Tilt Strength; масштабируем её значение.
    @Redirect(method = "tiltViewWhenHurt",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;"))
    @SuppressWarnings("rawtypes")
    private Object horizon$hurtCam(SimpleOption option) {
        Object value = option.getValue();
        if (value instanceof Double d) {
            return d * PvpConfig.getHurtCam();
        }
        return value;
    }
}
