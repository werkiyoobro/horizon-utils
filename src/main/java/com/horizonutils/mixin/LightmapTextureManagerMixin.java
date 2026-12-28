package com.horizonutils.mixin;

import com.horizonutils.PvpConfig;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * FullBright через lightmap: подменяет только значение гаммы, которое уходит
 * в расчёт яркости. Настройка gamma в GameOptions не изменяется.
 */
@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    // В update(float) вызовы SimpleOption.getValue(): 0 — hideLightningFlashes,
    // 1 — darknessEffectScale, 2 — gamma
    @Redirect(method = "update",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;",
                    ordinal = 2))
    @SuppressWarnings("rawtypes")
    private Object horizon$fullbright(SimpleOption option) {
        if (PvpConfig.isFullbright()) {
            return Double.valueOf(10.0D);
        }
        return option.getValue();
    }
}
