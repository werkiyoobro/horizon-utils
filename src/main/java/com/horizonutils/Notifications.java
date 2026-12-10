package com.horizonutils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

/** Короткие всплывающие сообщения сверху экрана (в игре и в меню). */
public final class Notifications {
    private static final long DURATION_MS = 3000L;
    private static final long FADE_MS = 350L;

    private static String message = null;
    private static long shownAt = 0;
    private static long hideAt = 0;

    private Notifications() {}

    public static void show(String text) {
        message = text;
        shownAt = System.currentTimeMillis();
        hideAt = shownAt + DURATION_MS;
    }

    /** Для HUD-элемента: сигнатура совпадает с HudElement. */
    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        render(context, MinecraftClient.getInstance());
    }

    public static void render(DrawContext context, MinecraftClient client) {
        if (message == null || client == null) return;

        long now = System.currentTimeMillis();
        if (now >= hideAt) {
            message = null;
            return;
        }

        float alpha = Math.min(1f, Math.min((now - shownAt) / (float) FADE_MS, (hideAt - now) / (float) FADE_MS));
        int alphaByte = Math.max(0, Math.min(255, Math.round(alpha * 255f)));

        int width = client.textRenderer.getWidth(message) + 18;
        int height = 18;
        int x = (context.getScaledWindowWidth() - width) / 2;
        int y = 8;

        int background = (Math.round(alpha * 0x90) << 24);
        context.fill(x, y, x + width, y + height, background);
        int border = (alphaByte << 24) | 0xFFAA00;
        context.fill(x, y, x + width, y + 1, border);
        context.fill(x, y + height - 1, x + width, y + height, border);
        context.fill(x, y, x + 1, y + height, border);
        context.fill(x + width - 1, y, x + width, y + height, border);

        int textColor = (alphaByte << 24) | 0xFFFFFF;
        context.drawCenteredTextWithShadow(client.textRenderer, message, x + width / 2, y + 5, textColor);
    }
}
