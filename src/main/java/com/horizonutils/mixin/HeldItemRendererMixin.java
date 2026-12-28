package com.horizonutils.mixin;

import com.horizonutils.PvpConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low Shield: поднятый в первой руке щит рисуется ниже и чуть меньше. */
@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    private static final String RENDER_ITEM_TARGET =
            "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem("
                    + "Lnet/minecraft/entity/LivingEntity;"
                    + "Lnet/minecraft/item/ItemStack;"
                    + "Lnet/minecraft/item/ItemDisplayContext;"
                    + "Lnet/minecraft/client/util/math/MatrixStack;"
                    + "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V";

    @Inject(method = "renderFirstPersonItem",
            at = @At(value = "INVOKE", target = RENDER_ITEM_TARGET, shift = At.Shift.BEFORE))
    private void horizon$lowShieldBefore(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                         float swingProgress, ItemStack stack, float equipProgress,
                                         MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                         CallbackInfo ci) {
        if (!PvpConfig.isLowShield() || !isRaisedShield(player, hand, stack)) return;
        matrices.push();
        matrices.translate(0.0F, -0.25F, 0.0F);
        matrices.scale(0.8F, 0.8F, 0.8F);
    }

    @Inject(method = "renderFirstPersonItem",
            at = @At(value = "INVOKE", target = RENDER_ITEM_TARGET, shift = At.Shift.AFTER))
    private void horizon$lowShieldAfter(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                        float swingProgress, ItemStack stack, float equipProgress,
                                        MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                        CallbackInfo ci) {
        if (!PvpConfig.isLowShield() || !isRaisedShield(player, hand, stack)) return;
        matrices.pop();
    }

    private static boolean isRaisedShield(AbstractClientPlayerEntity player, Hand hand, ItemStack stack) {
        return stack.getItem() instanceof ShieldItem
                && player.isUsingItem()
                && player.getActiveHand() == hand
                && player.getItemUseTimeLeft() > 0;
    }
}
