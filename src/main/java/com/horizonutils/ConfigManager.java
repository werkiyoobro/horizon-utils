package com.horizonutils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    public static class CommandEntry {
        public String command;
        public int keyCode;
        public boolean enabled = true;
        public boolean ctrl = false;
        public boolean alt = false;
        public boolean shift = false;
        // Время последней отправки (мс). transient — в JSON не сохраняется.
        public transient long lastUsed = 0;

        public CommandEntry(String command, int keyCode) {
            this.command = command;
            this.keyCode = keyCode;
        }
    }

    private static final List<CommandEntry> commands = new ArrayList<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "horizon-utils.json");
    // Старое имя файла (QuickCommands) — нужно только для миграции
    private static final File LEGACY_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "quickcommands.json");

    public static void load() {
        File source = FILE.exists() ? FILE : LEGACY_FILE;
        if (source.exists()) {
            try (FileReader reader = new FileReader(source)) {
                CommandEntry[] loaded = GSON.fromJson(reader, CommandEntry[].class);
                commands.clear();
                if (loaded != null) {
                    for (CommandEntry entry : loaded) commands.add(entry);
                }
                // Перенесли настройки из старого файла — сохраняем под новым именем
                if (source == LEGACY_FILE) save();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(commands, writer);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static List<CommandEntry> getCommands() { return commands; }
    public static void addCommand(String cmd, int key) {
        commands.add(new CommandEntry(cmd, key));
        save();
    }
    public static void removeCommand(int index) {
        commands.remove(index);
        save();
    }
    public static void updateCommand(int index, String cmd, int key) {
        if (index < 0 || index >= commands.size()) return;
        CommandEntry entry = commands.get(index);
        entry.command = cmd;
        entry.keyCode = key;
        save();
    }
}
