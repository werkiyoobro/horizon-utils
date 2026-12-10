package com.horizonutils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AddCommandScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 200;

    private final Screen parent;
    private final int editIndex;
    private TextFieldWidget commandField;
    private ButtonWidget keyButton;
    private int selectedKey = GLFW.GLFW_KEY_UNKNOWN;
    private boolean waitingForKey = false;
    private Text errorText = null; // Для красного текста ошибки

    public AddCommandScreen(Screen parent) {
        this(parent, -1);
    }

    public AddCommandScreen(Screen parent, int editIndex) {
        super(Text.literal(editIndex >= 0 ? "Редактирование команды" : "Новая команда"));
        this.parent = parent;
        this.editIndex = editIndex;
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

        this.commandField = new TextFieldWidget(this.textRenderer, left + 20, top + 50,
                PANEL_WIDTH - 40, 20, Text.literal("Команда..."));
        this.commandField.setMaxLength(256);
        this.addDrawableChild(this.commandField);

        this.keyButton = ButtonWidget.builder(Text.literal("Назначить клавишу..."), button -> {
            this.waitingForKey = true;
            this.errorText = null;
            this.keyButton.setMessage(Text.literal("Нажмите клавишу..."));
        }).dimensions(left + 20, top + 84, PANEL_WIDTH - 40, 20).build();
        this.addDrawableChild(this.keyButton);

        // Если редактируем существующую команду — заполняем поля текущими значениями
        if (this.editIndex >= 0 && this.editIndex < ConfigManager.getCommands().size()) {
            ConfigManager.CommandEntry entry = ConfigManager.getCommands().get(this.editIndex);
            this.commandField.setText(entry.command);
            this.selectedKey = entry.keyCode;
            String keyName = InputUtil.Type.KEYSYM.createFromCode(entry.keyCode).getLocalizedText().getString();
            this.keyButton.setMessage(Text.literal("Кнопка: " + keyName));
        }

        int buttonWidth = (PANEL_WIDTH - 50) / 2;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), button -> {
            if (!this.commandField.getText().isEmpty() && this.selectedKey != GLFW.GLFW_KEY_UNKNOWN) {
                if (this.editIndex >= 0) {
                    ConfigManager.updateCommand(this.editIndex, this.commandField.getText(), this.selectedKey);
                } else {
                    ConfigManager.addCommand(this.commandField.getText(), this.selectedKey);
                }
                if (this.client != null) this.client.setScreen(this.parent);
            }
        }).dimensions(left + 20, top + 150, buttonWidth, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Отмена"), button -> {
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(left + 30 + buttonWidth, top + 150, buttonWidth, 20).build());
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        if (this.waitingForKey) {
            int keyCode = input.key();

            // 1. Проверяем, не занята ли клавиша другой нашей командой
            for (int i = 0; i < ConfigManager.getCommands().size(); i++) {
                if (i == this.editIndex) continue;
                ConfigManager.CommandEntry other = ConfigManager.getCommands().get(i);
                if (other.keyCode == keyCode) {
                    this.errorText = Text.literal("Клавиша уже занята командой: " + other.command);
                    return true;
                }
            }

            // 2. Проверяем конфликт с текущими настройками игры
            //    (сравниваем с реально назначенной клавишей, а не с дефолтной)
            if (this.client != null) {
                String pressedKey = InputUtil.Type.KEYSYM.createFromCode(keyCode).getTranslationKey();
                for (KeyBinding vanillaKey : this.client.options.allKeys) {
                    if (vanillaKey.getBoundKeyTranslationKey().equals(pressedKey)) {
                        this.errorText = Text.literal("Эта кнопка уже занята в настройках игры!");
                        return true;
                    }
                }
            }

            this.selectedKey = keyCode;
            String keyName = InputUtil.Type.KEYSYM.createFromCode(this.selectedKey).getLocalizedText().getString();
            this.keyButton.setMessage(Text.literal("Кнопка: " + keyName));
            this.waitingForKey = false;
            this.errorText = null; // Очищаем ошибку при успехе
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.drawPanel(context);

        int top = this.panelTop();

        // Заголовок в верхней части панели
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, top + 14, 0xFFFFFFFF);

        // Отрисовка красного текста ошибки, если она есть
        if (this.errorText != null) {
            context.drawCenteredTextWithShadow(this.textRenderer, this.errorText, this.width / 2, top + 118, 0xFFFF5555);
        }

        // Поле ввода и кнопки рисуем поверх панели
        super.render(context, mouseX, mouseY, delta);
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
}
