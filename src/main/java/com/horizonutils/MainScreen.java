package com.horizonutils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

public class MainScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 220;
    private static final int ROW_HEIGHT = 22;
    private static final int MAX_ROWS = 6;
    private static final int MUSIC_ROWS = 5;
    private static final int TAB_Y = 28;
    private static final int TAB_HEIGHT = 18;
    private static final int TAB_WIDTH = 67;
    private static final int TAB_GAP = 4;
    private static final int CONTENT_TOP = 52;

    private enum Tab { COMMANDS, MUSIC, HUD, PVP }

    private static final String[] TAB_LABELS = {"Команды", "Музыка", "FPS и Пинг", "PvP"};

    private Tab tab = Tab.COMMANDS;
    private int commandScroll = 0;
    private int musicScroll = 0;
    // Список пластинок кэшируется на время жизни экрана
    private List<MusicPlayer.Song> songs = null;
    // Нужно, чтобы вовремя пересобрать кнопки после смены трека (в т.ч. в плейлисте)
    private Identifier lastSongId = null;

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
        for (Tab value : Tab.values()) {
            final Tab next = value;
            int tabX = left + 10 + value.ordinal() * (TAB_WIDTH + TAB_GAP);
            this.addDrawableChild(ButtonWidget.builder(Text.literal(TAB_LABELS[value.ordinal()]), button -> switchTab(next))
                    .dimensions(tabX, top + TAB_Y, TAB_WIDTH, TAB_HEIGHT).build());
        }

        if (this.tab == Tab.COMMANDS) {
            this.initCommands(left, top);
        } else if (this.tab == Tab.MUSIC) {
            this.initMusic(left, top);
        } else if (this.tab == Tab.HUD) {
            this.initHud(left, top);
        } else {
            this.initPvp(left, top);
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
        this.lastSongId = MusicPlayer.getCurrentId();

        int listTop = top + CONTENT_TOP;
        int maxScroll = Math.max(0, this.songs.size() - MUSIC_ROWS);
        if (this.musicScroll > maxScroll) this.musicScroll = maxScroll;

        int lastRow = Math.min(this.songs.size(), this.musicScroll + MUSIC_ROWS);
        for (int i = this.musicScroll; i < lastRow; i++) {
            MusicPlayer.Song song = this.songs.get(i);
            int rowY = listTop + (i - this.musicScroll) * ROW_HEIGHT;
            boolean playing = MusicPlayer.isCurrent(song.id());

            this.addDrawableChild(ButtonWidget.builder(Text.literal(playing ? "■" : "▶"), button -> {
                MusicPlayer.toggle(this.client, song);
                this.clearAndInit();
            }).dimensions(left + PANEL_WIDTH - 58, rowY, 48, 20).build());
        }

        int buttonY = top + PANEL_HEIGHT - 30;
        int buttonWidth = 90;

        // Повтор текущей пластинки (или всего плейлиста по кругу)
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Повтор: " + (MusicConfig.isRepeat() ? "Вкл" : "Выкл")), button -> {
                    MusicConfig.toggleRepeat();
                    Notifications.show(MusicConfig.isRepeat()
                            ? "Эта музыка теперь будет повторяться"
                            : "Повтор выключен");
                    this.clearAndInit();
                }).dimensions(left + 10, buttonY, buttonWidth, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Плейлисты"), button -> {
            if (this.client != null) this.client.setScreen(new PlaylistListScreen(this));
        }).dimensions(left + 105, buttonY, buttonWidth, 20).build());

        ButtonWidget stopButton = ButtonWidget.builder(Text.literal("Стоп"), button -> {
            MusicPlayer.stop(this.client);
            this.clearAndInit();
        }).dimensions(left + 200, buttonY, buttonWidth, 20).build();
        stopButton.active = MusicPlayer.isPlaying(this.client);
        this.addDrawableChild(stopButton);
    }

    private void initHud(int left, int top) {
        int y = top + CONTENT_TOP;
        int width = (PANEL_WIDTH - 30) / 2; // 135, два столбца с отступами 10/10/10

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("FPS: " + (HudConfig.isShowFps() ? "Вкл" : "Выкл")), button -> {
                    HudConfig.toggleFps();
                    this.clearAndInit();
                }).dimensions(left + 10, y, width, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Пинг: " + (HudConfig.isShowPing() ? "Вкл" : "Выкл")), button -> {
                    HudConfig.togglePing();
                    this.clearAndInit();
                }).dimensions(left + 10 + width + 10, y, width, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Переместить"), button -> {
            if (this.client != null) this.client.setScreen(new HudPositionScreen(this));
        }).dimensions(left + 10, y + 28, width, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить"), button -> {
            HudConfig.resetPosition();
            this.clearAndInit();
        }).dimensions(left + 10 + width + 10, y + 28, width, 20).build());
    }

    private void initPvp(int left, int top) {
        int y = top + CONTENT_TOP;
        int columnWidth = (PANEL_WIDTH - 30) / 2; // 135, два столбца с отступами 10/10/10
        int leftX = left + 10;
        int rightX = left + 10 + columnWidth + 10;

        // Low Fire: три положения по кругу
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Огонь: " + lowFireName()), button -> {
                    PvpConfig.cycleLowFire();
                    this.clearAndInit();
                }).dimensions(leftX, y, PANEL_WIDTH - 20, 20).build());

        // Ряд 1: Low Shield / Low Totem
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Low Shield: " + onOff(PvpConfig.isLowShield())), button -> {
                    PvpConfig.toggleLowShield();
                    this.clearAndInit();
                }).dimensions(leftX, y + 24, columnWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Low Totem: " + onOff(PvpConfig.isLowTotem())), button -> {
                    PvpConfig.toggleLowTotem();
                    this.clearAndInit();
                }).dimensions(rightX, y + 24, columnWidth, 20).build());

        // Ряд 2: ArmorHUD / Totem Counter
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("ArmorHUD: " + onOff(PvpConfig.isArmorHud())), button -> {
                    PvpConfig.toggleArmorHud();
                    this.clearAndInit();
                }).dimensions(leftX, y + 48, columnWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Totem Counter: " + onOff(PvpConfig.isTotemCounter())), button -> {
                    PvpConfig.toggleTotemCounter();
                    this.clearAndInit();
                }).dimensions(rightX, y + 48, columnWidth, 20).build());

        // Ряд 3: FullBright / Static FOV
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("FullBright: " + onOff(PvpConfig.isFullbright())), button -> {
                    PvpConfig.toggleFullbright();
                    this.clearAndInit();
                }).dimensions(leftX, y + 72, columnWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Static FOV: " + onOff(PvpConfig.isStaticFov())), button -> {
                    PvpConfig.toggleStaticFov();
                    this.clearAndInit();
                }).dimensions(rightX, y + 72, columnWidth, 20).build());

        // Ряд 4: HurtCam / Particle Toggle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("HurtCam: " + hurtCamName()), button -> {
                    PvpConfig.cycleHurtCam();
                    this.clearAndInit();
                }).dimensions(leftX, y + 96, columnWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Particle Toggle: " + onOff(PvpConfig.isParticlesEnabled())), button -> {
                    PvpConfig.toggleParticles();
                    this.clearAndInit();
                }).dimensions(rightX, y + 96, columnWidth, 20).build());
    }

    private static String onOff(boolean value) {
        return value ? "Вкл" : "Выкл";
    }

    private static String lowFireName() {
        return switch (PvpConfig.getLowFire()) {
            case 0 -> "Без огня";
            case 1 -> "Мелкий";
            default -> "Ванильный";
        };
    }

    private static String hurtCamName() {
        float strength = PvpConfig.getHurtCam();
        if (strength >= 0.75f) return "Обычная";
        if (strength >= 0.25f) return "Слабая";
        return "Выкл";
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
        int accentX = left + 10 + this.tab.ordinal() * (TAB_WIDTH + TAB_GAP);
        context.fill(accentX, top + TAB_Y + TAB_HEIGHT, accentX + TAB_WIDTH, top + TAB_Y + TAB_HEIGHT + 2, 0xFFFFAA00);

        if (this.tab == Tab.COMMANDS) {
            this.renderCommands(context, left, top);
        } else if (this.tab == Tab.MUSIC) {
            this.renderMusic(context, left, top);
        } else if (this.tab == Tab.HUD) {
            this.renderHud(context, left, top);
        } else {
            this.renderPvp(context, left, top);
        }

        // Кнопки рисуем последними, чтобы они были поверх текста
        super.render(context, mouseX, mouseY, delta);
        // Всплывающие сообщения сверху (в игре их рисует HUD-элемент)
        Notifications.render(context, this.client);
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

        this.drawScrollbar(context, listTop, ConfigManager.getCommands().size(), this.commandScroll, MAX_ROWS);
    }

    private void renderMusic(DrawContext context, int left, int top) {
        int listTop = top + CONTENT_TOP;
        List<MusicPlayer.Song> list = this.songs != null ? this.songs : List.of();

        // Смена трека (в том числе автоматический переход в плейлисте) — обновляем кнопки
        Identifier currentId = MusicPlayer.getCurrentId();
        boolean changed = currentId == null ? this.lastSongId != null : !currentId.equals(this.lastSongId);
        if (changed) {
            this.lastSongId = currentId;
            if (this.client != null) this.client.execute(this::clearAndInit);
        }

        if (list.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Пластинки доступны в мире"), this.width / 2, listTop + 40, 0xFF9A9A9A);
        } else {
            int lastRow = Math.min(list.size(), this.musicScroll + MUSIC_ROWS);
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

        // «Сейчас играет» над кнопками
        boolean playingNow = MusicPlayer.isPlaying(this.client);
        String nowPlaying;
        if (playingNow) {
            nowPlaying = "Сейчас: " + MusicPlayer.getCurrentTitle();
            if (MusicPlayer.getPlaylistName() != null) {
                nowPlaying += " · " + MusicPlayer.getPlaylistName()
                        + " (" + MusicPlayer.getQueuePosition() + "/" + MusicPlayer.getQueueSize() + ")";
            }
        } else {
            nowPlaying = "Ничего не играет";
        }
        String visible = this.textRenderer.trimToWidth(nowPlaying, PANEL_WIDTH - 24);
        context.drawTextWithShadow(this.textRenderer, visible, left + 12, top + PANEL_HEIGHT - 53,
                playingNow ? 0xFF7CFF7C : 0xFF9A9A9A);

        this.drawScrollbar(context, listTop, list.size(), this.musicScroll, MUSIC_ROWS);
    }

    private void renderHud(DrawContext context, int left, int top) {
        context.drawTextWithShadow(this.textRenderer, "Индикаторы видны только в игре",
                left + 12, top + 112, 0xFF9A9A9A);

        context.drawTextWithShadow(this.textRenderer, "Предпросмотр:", left + 12, top + 132, 0xFF9A9A9A);

        boolean any = HudConfig.isShowFps() || HudConfig.isShowPing();
        int fps = this.client != null ? this.client.getCurrentFps() : 0;
        int ping = this.client != null ? HudOverlay.getPing(this.client) : -1;

        if (any && this.client != null) {
            HudOverlay.drawAt(context, this.client, left + 12, top + 144,
                    HudConfig.isShowFps(), HudConfig.isShowPing(), fps, ping, false);
        } else {
            context.drawTextWithShadow(this.textRenderer, "Оба индикатора выключены",
                    left + 12, top + 144, 0xFF9A9A9A);
        }

        context.drawTextWithShadow(this.textRenderer, "Позиция: " + positionName(),
                left + 12, top + 166, 0xFFFFFFFF);

        String hint = this.textRenderer.trimToWidth(
                "Кнопка «Переместить» открывает режим, где оверлей перетаскивается мышью",
                PANEL_WIDTH - 24);
        context.drawTextWithShadow(this.textRenderer, hint, left + 12, top + PANEL_HEIGHT - 23, 0xFF9A9A9A);
    }

    private void renderPvp(DrawContext context, int left, int top) {
        context.drawTextWithShadow(this.textRenderer, "Настройки применяются сразу",
                left + 12, top + PANEL_HEIGHT - 23, 0xFF9A9A9A);
    }

    private static String positionName() {
        if (Math.abs(HudConfig.getX() - 1f) < 0.02f && Math.abs(HudConfig.getY()) < 0.02f) {
            return "справа вверху";
        }
        return Math.round(HudConfig.getX() * 100) + "% / " + Math.round(HudConfig.getY() * 100) + "%";
    }

    private static String formatDuration(float seconds) {
        int total = Math.max(0, Math.round(seconds));
        return (total / 60) + ":" + String.format("%02d", total % 60);
    }

    private void drawPanel(DrawContext context) {
        Ui.panel(context, this.panelLeft(), this.panelTop(), PANEL_WIDTH, PANEL_HEIGHT);
    }

    private void drawScrollbar(DrawContext context, int listTop, int total, int scroll, int rows) {
        Ui.scrollbar(context, this.panelLeft() + PANEL_WIDTH - 8, listTop, rows, ROW_HEIGHT, total, scroll);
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

        int rows = this.tab == Tab.MUSIC ? MUSIC_ROWS : MAX_ROWS;
        int total = switch (this.tab) {
            case COMMANDS -> ConfigManager.getCommands().size();
            case MUSIC -> this.songs != null ? this.songs.size() : 0;
            case HUD, PVP -> 0;
        };
        int maxScroll = Math.max(0, total - rows);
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
