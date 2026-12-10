package com.horizonutils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

/** Отрисовка оверлея «FPS и пинг» в правом верхнем углу (или где выбрал игрок). */
public final class HudOverlay {
    private static final int MARGIN = 4;
    private static final int PADDING = 3;
    private static final int LINE_HEIGHT = 9;
    private static final String SEPARATOR = "  |  ";

    private HudOverlay() {}

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        if (!HudConfig.isShowFps() && !HudConfig.isShowPing()) return;

        int fps = client.getCurrentFps();
        int ping = getPing(client);
        boolean showFps = HudConfig.isShowFps();
        boolean showPing = HudConfig.isShowPing();

        int[] size = measure(client, showFps, showPing, fps, ping);
        int[] pos = HudConfig.resolvePosition(context.getScaledWindowWidth(), context.getScaledWindowHeight(),
                size[0], size[1]);
        drawAt(context, client, pos[0], pos[1], showFps, showPing, fps, ping, false);
    }

    /** Размер оверлея в пикселях. */
    public static int[] measure(MinecraftClient client, boolean showFps, boolean showPing, int fps, int ping) {
        int width = 0;
        boolean first = true;
        if (showFps) {
            width += client.textRenderer.getWidth(fpsText(fps));
            first = false;
        }
        if (showPing) {
            if (!first) width += client.textRenderer.getWidth(SEPARATOR);
            width += client.textRenderer.getWidth(pingText(ping));
        }
        return new int[]{width + PADDING * 2, LINE_HEIGHT + PADDING * 2};
    }

    public static void drawAt(DrawContext context, MinecraftClient client, int x, int y,
                              boolean showFps, boolean showPing, int fps, int ping, boolean highlighted) {
        int[] size = measure(client, showFps, showPing, fps, ping);
        int width = size[0];
        int height = size[1];

        context.fill(x, y, x + width, y + height, 0x90000000);
        int border = highlighted ? 0xFFFFAA00 : 0x30FFFFFF;
        context.fill(x, y, x + width, y + 1, border);
        context.fill(x, y + height - 1, x + width, y + height, border);
        context.fill(x, y, x + 1, y + height, border);
        context.fill(x + width - 1, y, x + width, y + height, border);

        int textX = x + PADDING;
        int textY = y + PADDING;
        boolean first = true;

        if (showFps) {
            String text = fpsText(fps);
            context.drawTextWithShadow(client.textRenderer, text, textX, textY, fpsColor(fps));
            textX += client.textRenderer.getWidth(text);
            first = false;
        }
        if (showPing) {
            if (!first) {
                context.drawTextWithShadow(client.textRenderer, SEPARATOR, textX, textY, 0xFF9A9A9A);
                textX += client.textRenderer.getWidth(SEPARATOR);
            }
            context.drawTextWithShadow(client.textRenderer, pingText(ping), textX, textY, pingColor(ping));
        }
    }

    public static int getPing(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) return -1;
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry != null ? entry.getLatency() : -1;
    }

    private static String fpsText(int fps) {
        return "FPS: " + fps;
    }

    private static String pingText(int ping) {
        return ping >= 0 ? "Ping: " + ping + " ms" : "Ping: —";
    }

    private static int fpsColor(int fps) {
        if (fps >= 60) return 0xFF7CFF7C;
        if (fps >= 30) return 0xFFFFD060;
        return 0xFFFF6B6B;
    }

    private static int pingColor(int ping) {
        if (ping < 0) return 0xFF9A9A9A;
        if (ping < 80) return 0xFF7CFF7C;
        if (ping < 150) return 0xFFFFD060;
        return 0xFFFF6B6B;
    }
}
