package com.example.quickcommands;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuickCommands implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("quickcommands");
    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Загрузка QuickCommands...");
        
        // Загружаем сохраненные команды из файла
        ConfigManager.load();

        // Регистрируем кнопку открытия меню
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.quickcommands.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                KeyBinding.Category.MISC
        ))

                    // Следим за нажатиями каждый тик игры
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // 1. Открытие меню
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new MainScreen());
                }
            }

            // 2. Отправка команд
            if (client.player != null && client.currentScreen == null) {
                for (ConfigManager.CommandEntry entry : ConfigManager.getCommands()) {
                    if (!entry.enabled) continue;

                    // ИСПРАВЛЕНИЕ: убрали .getHandle(), теперь передаем просто client.getWindow()
                    if (InputUtil.isKeyPressed(client.getWindow(), entry.keyCode)) {
                        
                        // Проверяем модификаторы (тоже убрали getHandle)
                        boolean ctrl = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL) || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL);
                        boolean alt = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_ALT) || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_ALT);
                        boolean shift = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT) || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);

                        if (entry.ctrl == ctrl && entry.alt == alt && entry.shift == shift) {
                            if (entry.command.startsWith("/")) {
                                client.player.networkHandler.sendChatCommand(entry.command.substring(1));
                            } else {
                                client.player.networkHandler.sendChatMessage(entry.command);
                            }
                        }
                    }
                }
            }
        });
    }
}
