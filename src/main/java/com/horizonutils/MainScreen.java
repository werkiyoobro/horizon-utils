package com.horizonutils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.List;

public class MainScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 220;
    private static final int ROW_HEIGHT = 22;
    private static final int MAX_ROWS = 6;
    private static final int TAB_Y = 28;
    private static final int TAB_HEIGHT = 18;
    private static final int TAB_WIDTH = 136;
    private static final int CONTENT_TOP = 52;

    private enum Tab { COMMANDS, MUSIC }

    private Tab tab = Tab.COMMANDS;
    private int commandScroll = 0;
    private int musicScroll = 0;
    // Список пластинок кэшируется на время жизни экрана
    private List<MusicPlayer.Song> songs = null;
    // Нужно, чтобы вовремя пересобрать кнопки после естественного конца трека
    private boolean wasPlaying = false;

    public MainScreen() {
        super(Text.literal("Horizon Utils"));
    }

    private int panelLeft() {
        return (this.width - PANEL_WIDTH) / 2;
    }

    private int panelTop() {
        return (this.height - PANEL_HEIGHT) / 2;
    }

    private void switchTab(Tab next) {
        if (this.tab == next) return;
        this.tab = next;
        this.clearAndInit();
    }

    @Override
    protected void init() {
        int left = this.panelLeft();
        int top = this.panelTop();

        // Вкладки под заголовком
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Команды"), button -> switchTab(Tab.COMMANDS))
                .dimensions(left + 10, top + TAB_Y, TAB_WIDTH, TAB_HEIGHT).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Музыка"), button -> switchTab(Tab.MUSIC))
                .dimensions(left + PANEL_WIDTH - 10 - TAB_WIDTH, top + TAB_Y, TAB_WIDTH, TAB_HEIGHT).build());

        if (this.tab == Tab.COMMANDS) {
            this.initCommands(left, top);
        } else {
            this.initMusic(left, top);
        }
    }

    private void initCommands(int left, int top) {
        // Кнопка "+" внутри панели, под вкладками
        this.addDrawableChild(ButtonWidget.builder(Text.literal("+ Добавить команду"), button -> {
            if (this.client != null) this.client.setScreen(new AddCommandScreen(this));
        }).dimensions(left + 10, top + CONTENT_TOP, PANEL_WIDTH - 20, 20).build());

        int listTop = top + CONTENT_TOP + 26;
        int maxScroll = Math.max(0, ConfigManager.getCommands().size() - MAX_ROWS);
        if (this.commandScroll > maxScroll) this.commandScroll = maxScroll;

        int lastRow = Math.min(ConfigManager.getCommands().size(), this.commandScroll + MAX_ROWS);
        for (int i = this.commandScroll; i < lastRow; i++) {
            int finalI = i;
            int rowY = listTop + (i - this.commandScroll) * ROW_HEIGHT;

            // Кнопка-карандаш (редактирование)
            this.addDrawableChild(ButtonWidget.builder(Text.literal("✏"), button -> {
                if (this.client != null) this.client.setScreen(new AddCommandScreen(this, finalI));
            }).dimensions(left + PANEL_WIDTH - 54, rowY, 20, 20).build());

            // Кнопка-крестик (удаление)
            this.addDrawableChild(ButtonWidget.builder(Text.literal("✖"), button -> {
                ConfigManager.removeCommand(finalI);
                if (this.client != null) this.client.setScreen(new MainScreen());
            }).dimensions(left + PANEL_WIDTH - 30, rowY, 20, 20).build());
        }
    }

    private void initMusic(int left, int top) {
        if (this.songs == null) this.songs = MusicPlayer.getSongs(this.client);
        this.wasPlaying = MusicPlayer.isPlaying(this.client);

        int listTop = top + CONTENT_TOP;
        int maxScroll = Math.max(0, this.songs.size() - MAX_ROWS);
        if (this.musicScroll > maxScroll) this.musicScroll = maxScroll;

        int lastRow = Math.min(this.songs.size(), this.musicScroll + MAX_ROWS);
        for (int i = this.musicScroll; i < lastRow; i++) {
            MusicPlayer.Song song = this.songs.get(i);
            int rowY = listTop + (i - this.musicScroll) * ROW_HEIGHT;
            boolean playing = MusicPlayer.isCurrent(song.id());

            this.addDrawableChild(ButtonWidget.builder(Text.literal(playing ? "■" : "▶"), button -> {
                MusicPlayer.toggle(this.client, song);
                this.clearAndInit();
            }).dimensions(left + PANEL_WIDTH - 58, rowY, 48, 20).build());
        }

        // Кнопка остановки внизу панели
        ButtonWidget stopButton = ButtonWidget.builder(Text.literal("Стоп"), button -> {
            MusicPlayer.stop(this.client);
            this.clearAndInit();
        }).dimensions(left + PANEL_WIDTH - 74, top + PANEL_HEIGHT - 30, 64, 20).build();
        stopButton.active = MusicPlayer.isPlaying(this.client);
        this.addDrawableChild(stopButton);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Стандартный фон Майнкрафта (размытый мир) — он виден по краям панели
        super.renderBackground(context, mouseX, mouseY, delta);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.drawPanel(context);

        int left = this.panelLeft();
        int top = this.panelTop();

        // Заголовок в верхней части панели
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, top + 12, 0xFFFFFFFF);

        // Подсветка активной вкладки
        int accentX = this.tab == Tab.COMMANDS ? left + 10 : left + PANEL_WIDTH - 10 - TAB_WIDTH;
        context.fill(accentX, top + TAB_Y + TAB_HEIGHT, accentX + TAB_WIDTH, top + TAB_Y + TAB_HEIGHT + 2, 0xFFFFAA00);

        if (this.tab == Tab.COMMANDS) {
            this.renderCommands(context, left, top);
        } else {
            this.renderMusic(context, left, top);
        }

        // Кнопки рисуем последними, чтобы они были поверх текста
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderCommands(DrawContext context, int left, int top) {
        int listTop = top + CONTENT_TOP + 26;

        int lastRow = Math.min(ConfigManager.getCommands().size(), this.commandScroll + MAX_ROWS);
        for (int i = this.commandScroll; i < lastRow; i++) {
            ConfigManager.CommandEntry entry = ConfigManager.getCommands().get(i);
            String keyName = InputUtil.Type.KEYSYM.createFromCode(entry.keyCode).getLocalizedText().getString();
            String text = "[" + keyName + "] -> " + entry.command + (entry.enabled ? "" : "  [ВЫКЛ]");

            int rowY = listTop + (i - this.commandScroll) * ROW_HEIGHT;
            String visible = this.textRenderer.trimToWidth(text, 220);
            context.drawTextWithShadow(this.textRenderer, visible, left + 12, rowY + 6,
                    entry.enabled ? 0xFFFFFFFF : 0xFF9A9A9A);
        }

        this.drawScrollbar(context, listTop, ConfigManager.getCommands().size(), this.commandScroll);
    }

    private void renderMusic(DrawContext context, int left, int top) {
        int listTop = top + CONTENT_TOP;
        List<MusicPlayer.Song> list = this.songs != null ? this.songs : List.of();

        boolean playingNow = MusicPlayer.isPlaying(this.client);
        if (playingNow != this.wasPlaying) {
            this.wasPlaying = playingNow;
            // Трек закончился сам — обновляем значки ▶/■ следующим тиком
            if (this.client != null) this.client.execute(this::clearAndInit);
        }

        if (list.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Пластинки доступны в мире"), this.width / 2, listTop + 40, 0xFF9A9A9A);
        } else {
            int lastRow = Math.min(list.size(), this.musicScroll + MAX_ROWS);
            for (int i = this.musicScroll; i < lastRow; i++) {
                MusicPlayer.Song song = list.get(i);
                int rowY = listTop + (i - this.musicScroll) * ROW_HEIGHT;
                boolean playing = MusicPlayer.isCurrent(song.id());

                if (playing) {
                    context.fill(left + 6, rowY - 1, left + PANEL_WIDTH - 6, rowY + 21, 0x28FFAA00);
                }

                String title = this.textRenderer.trimToWidth(song.title().getString(), 196);
                context.drawTextWithShadow(this.textRenderer, title, left + 12, rowY + 6,
                        playing ? 0xFFFFD060 : 0xFFFFFFFF);

                String duration = formatDuration(song.lengthSeconds());
                int durationX = left + PANEL_WIDTH - 66 - this.textRenderer.getWidth(duration);
                context.drawTextWithShadow(this.textRenderer, duration, durationX, rowY + 6, 0xFF9A9A9A);
            }
        }

        // «Сейчас играет» + кнопка «Стоп» внизу панели
        int footerY = top + PANEL_HEIGHT - 23;
        String nowPlaying = MusicPlayer.isPlaying(this.client)
                ? "Сейчас: " + MusicPlayer.getCurrentTitle()
                : "Ничего не играет";
        String visible = this.textRenderer.trimToWidth(nowPlaying, 170);
        context.drawTextWithShadow(this.textRenderer, visible, left + 12, footerY,
                MusicPlayer.isPlaying(this.client) ? 0xFF7CFF7C : 0xFF9A9A9A);

        this.drawScrollbar(context, listTop, list.size(), this.musicScroll);
    }

    private static String formatDuration(float seconds) {
        int total = Math.max(0, Math.round(seconds));
        return (total / 60) + ":" + String.format("%02d", total % 60);
    }

    private void drawPanel(DrawContext context) {
        int left = this.panelLeft();
        int top = this.panelTop();

        // Тень под панелью
        context.fill(left + 4, top + 4, left + PANEL_WIDTH + 4, top + PANEL_HEIGHT + 4, 0x50000000);
        // Фон панели
        context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0181818);
        // Рамка
        int border = 0xFF5A5A5A;
        context.fill(left - 1, top - 1, left + PANEL_WIDTH + 1, top, border);
        context.fill(left - 1, top + PANEL_HEIGHT, left + PANEL_WIDTH + 1, top + PANEL_HEIGHT + 1, border);
        context.fill(left - 1, top, left, top + PANEL_HEIGHT, border);
        context.fill(left + PANEL_WIDTH, top, left + PANEL_WIDTH + 1, top + PANEL_HEIGHT, border);
        // Светлая линия сверху для объёма
        context.fill(left, top, left + PANEL_WIDTH, top + 1, 0x30FFFFFF);
        // Разделитель под заголовком
        context.fill(left + 10, top + 27, left + PANEL_WIDTH - 10, top + 28, 0x35FFFFFF);
    }

    private void drawScrollbar(DrawContext context, int listTop, int total, int scroll) {
        if (total <= MAX_ROWS) return;

        int height = MAX_ROWS * ROW_HEIGHT;
        int maxScroll = total - MAX_ROWS;
        int x = this.panelLeft() + PANEL_WIDTH - 8;

        context.fill(x, listTop, x + 2, listTop + height, 0x30FFFFFF);

        int thumbHeight = Math.max(18, height * MAX_ROWS / total);
        int thumbY = listTop + (height - thumbHeight) * scroll / maxScroll;
        context.fill(x, thumbY, x + 2, thumbY + thumbHeight, 0x90FFFFFF);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int left = this.panelLeft();
        int top = this.panelTop();
        boolean insidePanel = mouseX >= left && mouseX < left + PANEL_WIDTH
                && mouseY >= top && mouseY < top + PANEL_HEIGHT;
        if (!insidePanel || verticalAmount == 0) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        int total = this.tab == Tab.COMMANDS
                ? ConfigManager.getCommands().size()
                : (this.songs != null ? this.songs.size() : 0);
        int maxScroll = Math.max(0, total - MAX_ROWS);
        if (maxScroll <= 0) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        int current = this.tab == Tab.COMMANDS ? this.commandScroll : this.musicScroll;
        int next = Math.max(0, Math.min(maxScroll, current + (verticalAmount > 0 ? -1 : 1)));
        if (next != current) {
            if (this.tab == Tab.COMMANDS) this.commandScroll = next;
            else this.musicScroll = next;
            this.clearAndInit();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
