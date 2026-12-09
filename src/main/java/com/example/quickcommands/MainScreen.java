package com.example.quickcommands;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.client.util.InputUtil;

public class MainScreen extends Screen {
    public MainScreen() {
        super(Text.literal("Меню команд"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        
        // Кнопка "+" на самом верху (как на твоем рисунке)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§a+ Добавить команду"), button -> {
            if (this.client != null) this.client.setScreen(new AddCommandScreen(this));
        }).dimensions(centerX - 100, 40, 200, 20).build());

        // Список команд
        int y = 80;
        for (int i = 0; i < ConfigManager.getCommands().size(); i++) {
            ConfigManager.CommandEntry entry = ConfigManager.getCommands().get(i);
            
            String keyName = InputUtil.Type.KEYSYM.createFromCode(entry.keyCode).getLocalizedText().getString();
            String text = "§0[" + keyName + "] -> " + entry.command;

            // Кнопка-карандаш (редактирование)
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§e✏"), button -> {
                if (this.client != null) this.client.setScreen(new AddCommandScreen(this)); 
            }).dimensions(centerX + 50, y - 2, 20, 20).build());

            // Кнопка-крестик (удаление)
            int finalI = i;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§c✖"), button -> {
                ConfigManager.removeCommand(finalI);
                if (this.client != null) this.client.setScreen(new MainScreen()); 
            }).dimensions(centerX + 75, y - 2, 20, 20).build());

            y += 25;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Отрисовка стандартного непрозрачного фона (как в настройках игры)
        this.renderBackground(context, mouseX, mouseY, delta);

        // 2. Отрисовка заголовка
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);

        // 3. Отрисовка списка команд
        int centerX = this.width / 2;
        int y = 80;
        for (int i = 0; i < ConfigManager.getCommands().size(); i++) {
            ConfigManager.CommandEntry entry = ConfigManager.getCommands().get(i);
            String keyName = InputUtil.Type.KEYSYM.createFromCode(entry.keyCode).getLocalizedText().getString();
            String text = "[" + keyName + "] -> " + entry.command;

            // Рисуем текст белым цветом (0xFFFFFF), так как фон теперь темный
            context.drawTextWithShadow(this.textRenderer, text, centerX - 95, y, 0xFFFFFF);
            
            if (!entry.enabled) {
                context.drawTextWithShadow(this.textRenderer, "§c[ВЫКЛ]", centerX - 95, y + 10, 0xFF0000);
            }

            y += 25;
        }

        // 4. Отрисовка кнопок
        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override
    public boolean shouldPause() {
        return false; 
    }
}
