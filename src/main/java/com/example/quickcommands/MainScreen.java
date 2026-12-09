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
        int centerY = this.height / 2;
        
        // 1. Кнопка "+" на самом верху (как на твоем рисунке)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§a+"), button -> {
            if (this.client != null) this.client.setScreen(new AddCommandScreen(this));
        }).dimensions(centerX - 100, 30, 200, 20).build());

        // 2. Список команд
        int y = 70;
        for (int i = 0; i < ConfigManager.getCommands().size(); i++) {
            ConfigManager.CommandEntry entry = ConfigManager.getCommands().get(i);
            
            // Получаем название клавиши
            String keyName = InputUtil.Type.KEYSYM.createFromCode(entry.keyCode).getLocalizedText().getString();
            
            // Формируем текст: черный цвет (или темно-серый), клавиша в скобках, стрелочка и команда
            String text = "§0[" + keyName + "] -> " + entry.command;

            // Сама плашка команды (просто текст, отрисованный в render)
            // Но чтобы на нее можно было нажать, мы делаем невидимую кнопку поверх
            
            // Кнопка-карандаш (редактирование)
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§e✏"), button -> {
                // В будущем тут будет открытие экрана редактирования
                if (this.client != null) this.client.setScreen(new AddCommandScreen(this)); 
            }).dimensions(centerX + 50, y - 2, 20, 20).build());

            // Кнопка-крестик (удаление)
            int finalI = i;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§c✖"), button -> {
                ConfigManager.removeCommand(finalI);
                if (this.client != null) this.client.setScreen(new MainScreen()); // Перезагрузка меню
            }).dimensions(centerX + 75, y - 2, 20, 20).build());

            y += 25;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Отрисовка темно-синего фона (как на твоем рисунке)
        context.fill(0, 0, this.width, this.height, 0xCC2B3A5A); // Цвет с прозрачностью

        // Отрисовка заголовка
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 10, 0xFFFFFF);

        // Отрисовка списка команд (черным текстом)
        int centerX = this.width / 2;
        int y = 70;
        for (int i = 0; i < ConfigManager.getCommands().size(); i++) {
            ConfigManager.CommandEntry entry = ConfigManager.getCommands().get(i);
            String keyName = InputUtil.Type.KEYSYM.createFromCode(entry.keyCode).getLocalizedText().getString();
            String text = "[" + keyName + "] -> " + entry.command;

            // Рисуем черный текст слева (с небольшим отступом от центра)
            context.drawTextWithShadow(this.textRenderer, text, centerX - 95, y, 0x000000);
            
            // Отрисовка галочки вкл/выкл (опционально)
            if (!entry.enabled) {
                context.drawTextWithShadow(this.textRenderer, "§c[ВЫКЛ]", centerX - 95, y + 10, 0xFF0000);
            }

            y += 25;
        }

        // Отрисовка кнопок (вызывается автоматически, но super.render нужен)
        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override
    public boolean shouldPause() {
        return false; // Чтобы игра не ставилась на паузу при открытии меню (для серверов)
    }
}
