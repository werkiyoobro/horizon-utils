package com.horizonutils;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HorizonUtils implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("horizon-utils");
    // Кулдаун между отправками одной и той же команды
    private static final long COMMAND_COOLDOWN_MS = 1500L;
    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Загрузка Horizon Utils...");
        
        // Загружаем сохраненные команды и настройки оверлея, музыки и PvP
        ConfigManager.load();
        HudConfig.load();
        MusicConfig.load();
        PvpConfig.load();

        // Оверлей FPS/пинга, ArmorHUD, счётчик тотемов и всплывающие сообщения рисуются поверх ванильного HUD
        HudElementRegistry.addLast(Identifier.of("horizon-utils", "fps_ping"), HudOverlay::render);
        HudElementRegistry.addLast(Identifier.of("horizon-utils", "armor_hud"), ArmorHud::render);
        HudElementRegistry.addLast(Identifier.of("horizon-utils", "totem_counter"), TotemCounter::render);
        HudElementRegistry.addLast(Identifier.of("horizon-utils", "notifications"), Notifications::render);

        // Регистрируем кнопку открытия меню
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.horizon-utils.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                KeyBinding.Category.MISC
        ));

        // Следим за нажатиями
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Автопереход между треками плейлиста и повтор
            MusicPlayer.tick(client);

            // Открытие меню
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new MainScreen());
                }
            }

            // Пока играет пластинка, глушим ванильную фоновую музыку
            if (MusicPlayer.isPlaying(client)) {
                client.getMusicTracker().stop();
            }

            // Отправка команд
            if (client.player != null && client.currentScreen == null) {
                long now = System.currentTimeMillis();
                for (ConfigManager.CommandEntry entry : ConfigManager.getCommands()) {
                    if (!entry.enabled) continue;
                    // Кулдаун: не отправляем чаще, чем раз в 1.5 секунды
                    if (now - entry.lastUsed < COMMAND_COOLDOWN_MS) continue;

                    if (InputUtil.isKeyPressed(client.getWindow(), entry.keyCode)) {
                        
                        boolean ctrl = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL) || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL);
                        boolean alt = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_ALT) || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_ALT);
                        boolean shift = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT) || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);

                        if (entry.ctrl == ctrl && entry.alt == alt && entry.shift == shift) {
                            entry.lastUsed = now;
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
