package com.horizonutils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

/** Настройки оверлея FPS/пинга. Хранятся отдельно от команд. */
public final class HudConfig {
    public static class Data {
        public boolean showFps = true;
        public boolean showPing = true;
        // Доля свободного места по осям: 0 — левый/верхний край, 1 — правый/нижний
        public float x = 1.0f;
        public float y = 0.0f;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "horizon-utils-hud.json");
    private static Data data = new Data();

    private HudConfig() {}

    public static void load() {
        if (!FILE.exists()) return;
        try (FileReader reader = new FileReader(FILE)) {
            Data loaded = GSON.fromJson(reader, Data.class);
            if (loaded != null) {
                loaded.x = clamp01(loaded.x);
                loaded.y = clamp01(loaded.y);
                data = loaded;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(data, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isShowFps() { return data.showFps; }
    public static boolean isShowPing() { return data.showPing; }

    public static void toggleFps() {
        data.showFps = !data.showFps;
        save();
    }

    public static void togglePing() {
        data.showPing = !data.showPing;
        save();
    }

    public static float getX() { return data.x; }
    public static float getY() { return data.y; }

    /** Меняет позицию в памяти, без записи на диск (для перетаскивания). */
    public static void setPosition(float x, float y) {
        data.x = clamp01(x);
        data.y = clamp01(y);
    }

    public static void resetPosition() {
        data.x = 1.0f;
        data.y = 0.0f;
        save();
    }

    /** Координаты левого верхнего угла оверлея на экране. */
    public static int[] resolvePosition(int screenWidth, int screenHeight, int width, int height) {
        int margin = 4;
        int freeW = Math.max(0, screenWidth - width - margin * 2);
        int freeH = Math.max(0, screenHeight - height - margin * 2);
        int x = margin + Math.round(clamp01(data.x) * freeW);
        int y = margin + Math.round(clamp01(data.y) * freeH);
        return new int[]{x, y};
    }

    public static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
