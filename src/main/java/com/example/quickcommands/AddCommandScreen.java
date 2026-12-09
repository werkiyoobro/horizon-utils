package com.example.quickcommands;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AddCommandScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget commandField;
    private ButtonWidget keyButton;
    private int selectedKey = GLFW.GLFW_KEY_UNKNOWN;
    private boolean waitingForKey = false;
    private Text errorText = null; // Для красного текста ошибки

    public AddCommandScreen(Screen parent) {
        super(Text.literal("Новая команда"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.commandField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, this.height / 2 - 40, 200, 20, Text.literal("Команда..."));
        this.commandField.setMaxLength(256);
        this.addDrawableChild(this.commandField);

        this.keyButton = ButtonWidget.builder(Text.literal("Назначить клавишу..."), button -> {
            this.waitingForKey = true;
            this.errorText = null;
            this.keyButton.setMessage(Text.literal("Нажмите клавишу..."));
        }).dimensions(this.width / 2 - 100, this.height / 2, 200, 20).build();
        this.addDrawableChild(this.keyButton);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), button -> {
            if (!this.commandField.getText().isEmpty() && this.selectedKey != GLFW.GLFW_KEY_UNKNOWN) {
                ConfigManager.addCommand(this.commandField.getText(), this.selectedKey);
                if (this.client != null) this.client.setScreen(this.parent);
            }
        }).dimensions(this.width / 2 - 100, this.height / 2 + 40, 95, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Отмена"), button -> {
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(this.width / 2 + 5, this.height / 2 + 40, 95, 20).build());
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        if (this.waitingForKey) {
            int keyCode = input.key();
            
            // Проверяем на конфликты с игрой
            if (this.client != null) {
                for (KeyBinding vanillaKey : this.client.options.allKeys) {
                    // Сравниваем текущую назначенную кнопку игрока с нажатой
                    if (vanillaKey.getDefaultKey().getCode() == keyCode && vanillaKey.isDefault()) {
                        this.errorText = Text.literal("Эта кнопка уже занята игрой!");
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
        // ИСПРАВЛЕНО: убрали this.renderBackground
        super.render(context, mouseX, mouseY, delta);
        
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        
        // Отрисовка красного текста ошибки, если она есть
        if (this.errorText != null) {
            context.drawCenteredTextWithShadow(this.textRenderer, this.errorText, this.width / 2, this.height / 2 - 60, 0xFF0000);
        }
    }
}
