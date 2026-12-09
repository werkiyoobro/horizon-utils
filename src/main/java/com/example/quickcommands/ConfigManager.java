package com.example.quickcommands;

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

        public CommandEntry(String command, int keyCode) {
            this.command = command;
            this.keyCode = keyCode;
        }
    }

    private static final List<CommandEntry> commands = new ArrayList<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "quickcommands.json");

    public static void load() {
        if (FILE.exists()) {
            try (FileReader reader = new FileReader(FILE)) {
                CommandEntry[] loaded = GSON.fromJson(reader, CommandEntry[].class);
                commands.clear();
                if (loaded != null) {
                    for (CommandEntry entry : loaded) commands.add(entry);
                }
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
}
