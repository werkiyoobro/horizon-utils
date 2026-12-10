package com.horizonutils;

import net.minecraft.client.gui.DrawContext;

/** Общие элементы оформления: панель и полоса прокрутки. */
final class Ui {
    private Ui() {}

    static void panel(DrawContext context, int left, int top, int width, int height) {
        // Тень под панелью
        context.fill(left + 4, top + 4, left + width + 4, top + height + 4, 0x50000000);
        // Фон панели
        context.fill(left, top, left + width, top + height, 0xF0181818);
        // Рамка
        int border = 0xFF5A5A5A;
        context.fill(left - 1, top - 1, left + width + 1, top, border);
        context.fill(left - 1, top + height, left + width + 1, top + height + 1, border);
        context.fill(left - 1, top, left, top + height, border);
        context.fill(left + width, top, left + width + 1, top + height, border);
        // Светлая линия сверху для объёма
        context.fill(left, top, left + width, top + 1, 0x30FFFFFF);
        // Разделитель под заголовком
        context.fill(left + 10, top + 27, left + width - 10, top + 28, 0x35FFFFFF);
    }

    static void scrollbar(DrawContext context, int x, int listTop, int rows, int rowHeight, int total, int scroll) {
        if (total <= rows) return;

        int height = rows * rowHeight;
        int maxScroll = total - rows;

        context.fill(x, listTop, x + 2, listTop + height, 0x30FFFFFF);

        int thumbHeight = Math.max(18, height * rows / total);
        int thumbY = listTop + (height - thumbHeight) * scroll / maxScroll;
        context.fill(x, thumbY, x + 2, thumbY + thumbHeight, 0x90FFFFFF);
    }
}
