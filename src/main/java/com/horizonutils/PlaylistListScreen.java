package com.horizonutils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

/** Список плейлистов: создать, изменить, удалить, включить. */
public class PlaylistListScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 240;
    private static final int ROW_HEIGHT = 22;
    private static final int ROWS = 6;
    private static final int LIST_TOP = 62;

    private final Screen parent;
    private int scroll = 0;

    public PlaylistListScreen(Screen parent) {
        super(Text.literal("Плейлисты"));
        this.parent = parent;
    }

    private int panelLeft() {
        return (this.width - PANEL_WIDTH) / 2;
    }

    private int panelTop() {
        return (this.height - PANEL_HEIGHT) / 2;
    }

    @Override
    protected void init() {
        int left = this.panelLeft();
        int top = this.panelTop();

        this.addDrawableChild(ButtonWidget.builder(Text.literal("+ Создать плейлист"), button -> {
            if (this.client != null) this.client.setScreen(new PlaylistEditScreen(this, -1));
        }).dimensions(left + 10, top + 36, PANEL_WIDTH - 20, 20).build());

        List<MusicConfig.Playlist> playlists = MusicConfig.getPlaylists();
        int maxScroll = Math.max(0, playlists.size() - ROWS);
        if (this.scroll > maxScroll) this.scroll = maxScroll;

        int lastRow = Math.min(playlists.size(), this.scroll + ROWS);
        for (int i = this.scroll; i < lastRow; i++) {
            MusicConfig.Playlist playlist = playlists.get(i);
            int finalI = i;
            int rowY = top + LIST_TOP + (i - this.scroll) * ROW_HEIGHT;
            boolean playing = isPlayingPlaylist(playlist);

            this.addDrawableChild(ButtonWidget.builder(Text.literal(playing ? "■" : "▶"), button -> {
                if (isPlayingPlaylist(playlist)) {
                    MusicPlayer.stop(this.client);
                    Notifications.show("Воспроизведение остановлено");
                } else if (MusicPlayer.resolveSongs(this.client, playlist).isEmpty()) {
                    Notifications.show("В плейлисте нет доступных треков");
                } else {
                    MusicPlayer.playPlaylist(this.client, playlist);
                    Notifications.show("Играет плейлист «" + playlist.name + "»");
                }
                this.clearAndInit();
            }).dimensions(left + PANEL_WIDTH - 86, rowY, 20, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("✏"), button -> {
                if (this.client != null) this.client.setScreen(new PlaylistEditScreen(this, finalI));
            }).dimensions(left + PANEL_WIDTH - 60, rowY, 20, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("✖"), button -> {
                if (isPlayingPlaylist(playlist)) MusicPlayer.stop(this.client);
                MusicConfig.removePlaylist(finalI);
                Notifications.show("Плейлист удалён");
                this.clearAndInit();
            }).dimensions(left + PANEL_WIDTH - 34, rowY, 20, 20).build());
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button -> this.close())
                .dimensions(left + PANEL_WIDTH / 2 - 50, top + 206, 100, 20).build());
    }

    private boolean isPlayingPlaylist(MusicConfig.Playlist playlist) {
        return MusicPlayer.isPlaying(this.client)
                && MusicPlayer.getPlaylistName() != null
                && MusicPlayer.getPlaylistName().equals(playlist.name);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.drawPanel(context);

        int left = this.panelLeft();
        int top = this.panelTop();

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, top + 12, 0xFFFFFFFF);

        List<MusicConfig.Playlist> playlists = MusicConfig.getPlaylists();
        if (playlists.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, "Плейлистов пока нет",
                    this.width / 2, top + 88, 0xFF9A9A9A);
            context.drawCenteredTextWithShadow(this.textRenderer, "Создай первый кнопкой выше",
                    this.width / 2, top + 102, 0xFF9A9A9A);
        } else {
            int lastRow = Math.min(playlists.size(), this.scroll + ROWS);
            for (int i = this.scroll; i < lastRow; i++) {
                MusicConfig.Playlist playlist = playlists.get(i);
                int rowY = top + LIST_TOP + (i - this.scroll) * ROW_HEIGHT;
                boolean playing = isPlayingPlaylist(playlist);

                if (playing) {
                    context.fill(left + 6, rowY - 1, left + PANEL_WIDTH - 6, rowY + 21, 0x28FFAA00);
                }

                String text = playlist.name + "  ·  " + playlist.songs.size() + " тр.";
                String visible = this.textRenderer.trimToWidth(text, 180);
                context.drawTextWithShadow(this.textRenderer, visible, left + 12, rowY + 6,
                        playing ? 0xFFFFD060 : 0xFFFFFFFF);
            }
        }

        Ui.scrollbar(context, left + PANEL_WIDTH - 8, top + LIST_TOP, ROWS, ROW_HEIGHT,
                playlists.size(), this.scroll);

        super.render(context, mouseX, mouseY, delta);
        Notifications.render(context, this.client);
    }

    private void drawPanel(DrawContext context) {
        Ui.panel(context, this.panelLeft(), this.panelTop(), PANEL_WIDTH, PANEL_HEIGHT);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int total = MusicConfig.getPlaylists().size();
        int maxScroll = Math.max(0, total - ROWS);
        if (maxScroll <= 0 || verticalAmount == 0) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        int next = Math.max(0, Math.min(maxScroll, this.scroll + (verticalAmount > 0 ? -1 : 1)));
        if (next != this.scroll) {
            this.scroll = next;
            this.clearAndInit();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        } else {
            super.close();
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
