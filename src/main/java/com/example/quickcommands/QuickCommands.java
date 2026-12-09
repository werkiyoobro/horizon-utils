package com.example.quickcommands;

import net.fabricmc.api.ClientModInitializer;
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

        // В новых версиях Fabric категория - это объект, а не просто строка.
        // Используем стандартную категорию "Разное" (MISC), чтобы избежать ошибки.
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.quickcommands.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                KeyBinding.Category.MISC // <--- Вот наше исправление!
        ));
    }
}
