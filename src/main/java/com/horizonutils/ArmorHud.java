package com.horizonutils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;

/** ArmorHUD слева от хотбара: 4 слота брони с процентом прочности. */
public final class ArmorHud {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final int ICON_SIZE = 16;
    private static final int ROW_HEIGHT = 16;
    private static final int TEXT_GAP = 2;
    // Предупреждение о низкой прочности брони, пока она не починена
    private static final long LOW_DURABILITY_INTERVAL_MS = 2500L;
    private static long nextWarnAt = 0L;

    private ArmorHud() {}

    /** Для HUD-элемента: сигнатура совпадает с HudElement. */
    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (!PvpConfig.isArmorHud()) {
            nextWarnAt = 0L;
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        tickLowDurabilitySound(client);

        if (client.options.hudHidden) return;

        ClientPlayerEntity player = client.player;
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        // Правый край колонки — слева от хотбара (и от слота второй руки, если он виден)
        int right = screenWidth / 2 - 91 - 4;
        if (!player.getOffHandStack().isEmpty()) right -= 29;

        // Строка шлема сверху, ботинок — на уровне хотбара
        int top = screenHeight - 19 - (SLOTS.length - 1) * ROW_HEIGHT;

        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = player.getEquippedStack(SLOTS[i]);
            if (stack.isEmpty()) continue;

            int rowY = top + i * ROW_HEIGHT;
            String percentText = durabilityPercent(stack) + "%";
            int textWidth = client.textRenderer.getWidth(percentText);
            int totalWidth = ICON_SIZE + TEXT_GAP + textWidth;
            int x = right - totalWidth;

            context.drawItem(stack, x, rowY);
            context.drawTextWithShadow(client.textRenderer, percentText,
                    x + ICON_SIZE + TEXT_GAP, rowY + 4, durabilityColor(stack));
        }
    }

    private static void tickLowDurabilitySound(MinecraftClient client) {
        long now = System.currentTimeMillis();
        if (hasLowDurabilityArmor(client.player)) {
            if (now >= nextWarnAt) {
                nextWarnAt = now + LOW_DURABILITY_INTERVAL_MS;
                client.player.playSound(SoundEvents.ENTITY_ITEM_BREAK.value(), 0.7f, 1.2f);
            }
        } else {
            nextWarnAt = 0L;
        }
    }

    private static boolean hasLowDurabilityArmor(ClientPlayerEntity player) {
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = player.getEquippedStack(slot);
            if (stack.isEmpty() || !stack.isDamageable()) continue;
            int max = stack.getMaxDamage();
            if (max <= 0) continue;
            int remaining = max - stack.getDamage();
            if (remaining * 100 < max * 10) return true;
        }
        return false;
    }

    private static int durabilityPercent(ItemStack stack) {
        if (!stack.isDamageable()) return 100;
        int max = stack.getMaxDamage();
        if (max <= 0) return 100;
        int remaining = Math.max(0, max - stack.getDamage());
        return Math.round(remaining * 100f / max);
    }

    private static int durabilityColor(ItemStack stack) {
        int percent = durabilityPercent(stack);
        if (percent > 50) return 0xFF7CFF7C;
        if (percent > 20) return 0xFFFFD060;
        return 0xFFFF6B6B;
    }
}
