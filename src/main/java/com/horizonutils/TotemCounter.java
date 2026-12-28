package com.horizonutils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Счётчик тотемов бессмертия: инвентарь (36 слотов) + вторая рука. */
public final class TotemCounter {
    private static final int ICON_SIZE = 16;
    private static final int TEXT_GAP = 2;

    private TotemCounter() {}

    /** Для HUD-элемента: сигнатура совпадает с HudElement. */
    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (!PvpConfig.isTotemCounter()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int count = countTotems(client.player);
        String text = "x" + count;
        int textWidth = client.textRenderer.getWidth(text);

        int x = context.getScaledWindowWidth() / 2 + 91 + 4;
        int y = context.getScaledWindowHeight() - 19;
        int totalWidth = ICON_SIZE + TEXT_GAP + textWidth;

        context.fill(x - 2, y - 1, x + totalWidth + 2, y + ICON_SIZE + 1, 0x60000000);
        context.drawItem(Items.TOTEM_OF_UNDYING.getDefaultStack(), x, y);
        context.drawTextWithShadow(client.textRenderer, text,
                x + ICON_SIZE + TEXT_GAP, y + 4, count > 0 ? 0xFFFFFFFF : 0xFF9A9A9A);
    }

    private static int countTotems(ClientPlayerEntity player) {
        int count = 0;
        // Главная рука входит в список инвентаря, поэтому отдельно её не считаем
        for (ItemStack stack : player.getInventory().getMainStacks()) {
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
        }
        ItemStack offHand = player.getOffHandStack();
        if (offHand.isOf(Items.TOTEM_OF_UNDYING)) count += offHand.getCount();
        return count;
    }
}
