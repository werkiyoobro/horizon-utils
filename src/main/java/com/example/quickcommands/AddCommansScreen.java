package com.example.quickcommands;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AddCommandScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget commandField;
    private ButtonWidget keyButton;
    private int selectedKey = GLFW.GLFW_KEY_UNKNOWN;
    private boolean waitingForKey = false;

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
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.waitingForKey) {
            this.selectedKey = keyCode;
            String keyName = InputUtil.fromKeyCode(keyCode, scanCode).getLocalizedText().getString();
            this.keyButton.setMessage(Text.literal("Кнопка: " + keyName));
            this.waitingForKey = false;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}
