package com.horizonutils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Создание и редактирование плейлиста: название и набор пластинок. */
public class PlaylistEditScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 260;
    private static final int ROW_HEIGHT = 22;
    private static final int ROWS = 6;
    private static final int LIST_TOP = 66;

    private final Screen parent;
    private final int index;
    private String draftName;
    private final List<String> draftSongs;

    private TextFieldWidget nameField;
    private List<MusicPlayer.Song> songs = null;
    private int scroll = 0;
    private Text errorText = null;

    public PlaylistEditScreen(Screen parent, int index) {
        super(Text.literal(index >= 0 ? "Редактирование плейлиста" : "Новый плейлист"));
        this.parent = parent;
        this.index = index;

        MusicConfig.Playlist playlist = MusicConfig.getPlaylist(index);
        if (playlist != null) {
            this.draftName = playlist.name;
            this.draftSongs = new ArrayList<>(playlist.songs);
        } else {
            this.draftName = "";
            this.draftSongs = new ArrayList<>();
        }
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

        if (this.songs == null) this.songs = MusicPlayer.getSongs(this.client);

        this.nameField = new TextFieldWidget(this.textRenderer, left + 20, top + 38,
                PANEL_WIDTH - 40, 20, Text.literal("Название плейлиста"));
        this.nameField.setMaxLength(32);
        this.nameField.setText(this.draftName);
        this.nameField.setChangedListener(text -> {
            this.draftName = text;
            this.clearError();
        });
        this.addDrawableChild(this.nameField);

        int maxScroll = Math.max(0, this.songs.size() - ROWS);
        if (this.scroll > maxScroll) this.scroll = maxScroll;

        int lastRow = Math.min(this.songs.size(), this.scroll + ROWS);
        for (int i = this.scroll; i < lastRow; i++) {
            MusicPlayer.Song song = this.songs.get(i);
            int rowY = top + LIST_TOP + (i - this.scroll) * ROW_HEIGHT;
            String id = song.id().toString();
            boolean included = this.draftSongs.contains(id);

            this.addDrawableChild(ButtonWidget.builder(Text.literal(included ? "✔" : "+"), button -> {
                if (included) {
                    this.draftSongs.remove(id);
                } else {
                    this.draftSongs.add(id);
                }
                this.clearError();
                this.clearAndInit();
            }).dimensions(left + PANEL_WIDTH - 34, rowY, 20, 20).build());
        }

        int buttonWidth = (PANEL_WIDTH - 50) / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить"), button -> this.save())
                .dimensions(left + 20, top + 228, buttonWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Отмена"), button -> this.close())
                .dimensions(left + 30 + buttonWidth, top + 228, buttonWidth, 20).build());
    }

    private void clearError() {
        this.errorText = null;
    }

    private void save() {
        String name = this.nameField.getText().trim();
        if (name.isEmpty()) {
            this.errorText = Text.literal("Введи название плейлиста");
            return;
        }
        if (this.index >= 0) {
            MusicConfig.updatePlaylist(this.index, name, this.draftSongs);
        } else {
            MusicConfig.addPlaylist(name, this.draftSongs);
        }
        Notifications.show("Плейлист «" + name + "» сохранён");
        if (this.client != null) this.client.setScreen(this.parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.drawPanel(context);

        int left = this.panelLeft();
        int top = this.panelTop();

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, top + 12, 0xFFFFFFFF);
        String counter = "Выбрано: " + this.draftSongs.size();
        context.drawTextWithShadow(this.textRenderer, counter,
                left + PANEL_WIDTH - 10 - this.textRenderer.getWidth(counter), top + 14, 0xFF9A9A9A);

        if (this.songs.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, "Пластинки доступны в мире",
                    this.width / 2, top + 90, 0xFF9A9A9A);
        } else {
            int lastRow = Math.min(this.songs.size(), this.scroll + ROWS);
            for (int i = this.scroll; i < lastRow; i++) {
                MusicPlayer.Song song = this.songs.get(i);
                int rowY = top + LIST_TOP + (i - this.scroll) * ROW_HEIGHT;
                boolean included = this.draftSongs.contains(song.id().toString());

                if (included) {
                    context.fill(left + 6, rowY - 1, left + PANEL_WIDTH - 6, rowY + 21, 0x20FFAA00);
                }

                String title = this.textRenderer.trimToWidth(song.title().getString(), 210);
                context.drawTextWithShadow(this.textRenderer, title, left + 12, rowY + 6,
                        included ? 0xFFFFD060 : 0xFFFFFFFF);
            }
        }

        if (this.errorText != null) {
            context.drawCenteredTextWithShadow(this.textRenderer, this.errorText, this.width / 2,
                    top + 210, 0xFFFF5555);
        }

        Ui.scrollbar(context, left + PANEL_WIDTH - 8, top + LIST_TOP, ROWS, ROW_HEIGHT,
                this.songs.size(), this.scroll);

        super.render(context, mouseX, mouseY, delta);
        Notifications.render(context, this.client);
    }

    private void drawPanel(DrawContext context) {
        Ui.panel(context, this.panelLeft(), this.panelTop(), PANEL_WIDTH, PANEL_HEIGHT);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int total = this.songs != null ? this.songs.size() : 0;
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
