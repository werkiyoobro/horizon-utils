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
        int y = 40;
        for (int i = 0; i < ConfigManager.getCommands().size(); i++) {
            ConfigManager.CommandEntry entry = ConfigManager.getCommands().get(i);
            String keyName = InputUtil.Type.KEYSYM.createFromCode(entry.keyCode).getLocalizedText().getString();
            String text = (entry.enabled ? "§a[ON] " : "§c[OFF] ") + "[" + keyName + "] -> " + entry.command;
            
            this.addDrawableChild(ButtonWidget.builder(Text.literal(text), button -> {}).dimensions(this.width / 2 - 150, y, 300, 20).build());
            
            int finalI = i;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("X"), button -> {
                ConfigManager.removeCommand(finalI);
                if (this.client != null) this.client.setScreen(new MainScreen());
            }).dimensions(this.width / 2 + 155, y, 20, 20).build());
            
            y += 25;
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("+ Добавить команду"), button -> {
            if (this.client != null) this.client.setScreen(new AddCommandScreen(this));
        }).dimensions(this.width / 2 - 100, this.height - 40, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // В новых версиях renderBackground уже вызывается внутри super.render
        super.render(context, mouseX, mouseY, delta); 
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
    }
}
