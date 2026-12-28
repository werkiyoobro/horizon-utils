package com.horizonutils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

/** Настройки вкладки PvP. Хранятся в config/horizon-utils-pvp.json. */
public final class PvpConfig {
    public static class Data {
        // 0 — без огня, 1 — мелкий огонь, 2 — ванильный огонь
        public int lowFire = 2;
        public boolean lowShield = false;
        public boolean lowTotem = false;
        public boolean armorHud = false;
        public boolean fullbright = false;
        public boolean staticFov = false;
        public boolean totemCounter = false;
        // 1.0 — обычная тряска камеры, 0.5 — слабая, 0.0 — выключена
        public float hurtCam = 1.0f;
        public boolean particles = true;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "horizon-utils-pvp.json");
    private static Data data = new Data();

    private PvpConfig() {}

    public static void load() {
        if (!FILE.exists()) return;
        try (FileReader reader = new FileReader(FILE)) {
            Data loaded = GSON.fromJson(reader, Data.class);
            if (loaded != null) {
                loaded.lowFire = Math.max(0, Math.min(2, loaded.lowFire));
                loaded.hurtCam = Math.max(0f, Math.min(1f, loaded.hurtCam));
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

    // --- Low Fire ---
    public static int getLowFire() { return data.lowFire; }

    public static void cycleLowFire() {
        data.lowFire = (data.lowFire + 1) % 3;
        save();
    }

    // --- Low Shield ---
    public static boolean isLowShield() { return data.lowShield; }

    public static void toggleLowShield() {
        data.lowShield = !data.lowShield;
        save();
    }

    // --- Low Totem ---
    public static boolean isLowTotem() { return data.lowTotem; }

    public static void toggleLowTotem() {
        data.lowTotem = !data.lowTotem;
        save();
    }

    // --- ArmorHUD ---
    public static boolean isArmorHud() { return data.armorHud; }

    public static void toggleArmorHud() {
        data.armorHud = !data.armorHud;
        save();
    }

    // --- FullBright ---
    public static boolean isFullbright() { return data.fullbright; }

    public static void toggleFullbright() {
        data.fullbright = !data.fullbright;
        save();
    }

    // --- Static FOV ---
    public static boolean isStaticFov() { return data.staticFov; }

    public static void toggleStaticFov() {
        data.staticFov = !data.staticFov;
        save();
    }

    // --- Totem Counter ---
    public static boolean isTotemCounter() { return data.totemCounter; }

    public static void toggleTotemCounter() {
        data.totemCounter = !data.totemCounter;
        save();
    }

    // --- HurtCam ---
    public static float getHurtCam() { return data.hurtCam; }

    public static void cycleHurtCam() {
        if (data.hurtCam >= 0.75f) data.hurtCam = 0.5f;
        else if (data.hurtCam >= 0.25f) data.hurtCam = 0.0f;
        else data.hurtCam = 1.0f;
        save();
    }

    // --- Particle Toggle ---
    public static boolean isParticlesEnabled() { return data.particles; }

    public static void toggleParticles() {
        data.particles = !data.particles;
        save();
        if (!data.particles) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.particleManager != null) {
                client.particleManager.clearParticles();
            }
        }
    }
}
