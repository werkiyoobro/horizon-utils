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
        ));

        // Следим за нажатиями каждый тик игры
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // 1. Открытие меню (если нажали кнопку)
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new MainScreen());
                }
            }

            // 2. Отправка команд
            // Работает ТОЛЬКО если мы в игре (player != null) и нет открытых меню (currentScreen == null)
            if (client.player != null && client.currentScreen == null) {
                for (ConfigManager.CommandEntry entry : ConfigManager.getCommands()) {
                    if (!entry.enabled) continue; // Пропускаем выключенные

                    // Проверяем, зажата ли нужная кнопка
                    if (InputUtil.isKeyPressed(client.getWindow().getHandle(), entry.keyCode)) {
                        
                        // Проверяем зажатые модификаторы (Ctrl, Alt, Shift)
                        boolean ctrl = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL) || InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL);
                        boolean alt = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_ALT) || InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_ALT);
                        boolean shift = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_SHIFT) || InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT);

                        // Если комбинация совпадает с той, что в конфиге
                        if (entry.ctrl == ctrl && entry.alt == alt && entry.shift == shift) {
                            
                            // Отправляем в чат
                            if (entry.command.startsWith("/")) {
                                // Если есть слэш, отправляем как команду (без самого слэша)
                                client.player.networkHandler.sendChatCommand(entry.command.substring(1));
                            } else {
                                // Если слэша нет, отправляем как обычное сообщение
                                client.player.networkHandler.sendChatMessage(entry.command);
                            }
                        }
                    }
                }
            }
        });
    }
}
