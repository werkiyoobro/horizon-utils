package com.horizonutils;

import net.minecraft.block.jukebox.JukeboxSong;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Клиентский проигрыватель пластинок.
 * Звук слышит только сам игрок: это локальное воспроизведение, без сервера.
 */
public final class MusicPlayer {
    /** Одна пластинка из реестра JukeboxSong. */
    public record Song(Identifier id, Text title, float lengthSeconds, RegistryEntry<SoundEvent> sound) {}

    private static SoundInstance current;
    private static Identifier currentId;
    private static String currentTitle = "";
    private static long startedAt;
    private static long endTime;

    private MusicPlayer() {}

    /** Все пластинки текущего мира: ванильные и добавленные модами/датапаками. */
    public static List<Song> getSongs(MinecraftClient client) {
        List<Song> songs = new ArrayList<>();
        if (client == null || client.world == null) return songs;
        try {
            Registry<JukeboxSong> registry = client.world.getRegistryManager().getOrThrow(RegistryKeys.JUKEBOX_SONG);
            for (var entry : registry.getEntrySet()) {
                JukeboxSong song = entry.getValue();
                songs.add(new Song(entry.getKey().getValue(), song.description(),
                        song.lengthInSeconds(), song.soundEvent()));
            }
        } catch (Exception e) {
            HorizonUtils.LOGGER.warn("Не удалось прочитать реестр пластинок", e);
            return songs;
        }
        songs.sort(Comparator.comparing(song -> song.title().getString(), String.CASE_INSENSITIVE_ORDER));
        return songs;
    }

    /** Включает пластинку, а если она уже играет — останавливает. */
    public static void toggle(MinecraftClient client, Song song) {
        if (isCurrent(song.id())) {
            stop(client);
            return;
        }
        stop(client);
        if (client == null || client.player == null || client.getSoundManager() == null) return;
        if (!song.sound().hasKeyAndValue()) return;

        try {
            // Пока играет пластинка, ванильная фоновая музыка не нужна
            client.getMusicTracker().stop();
            RecordSoundInstance instance = new RecordSoundInstance(song.sound().value());
            client.getSoundManager().play(instance);

            current = instance;
            currentId = song.id();
            currentTitle = song.title().getString();
            startedAt = System.currentTimeMillis();
            // Небольшой запас, чтобы не оборвать хвост трека
            endTime = startedAt + Math.max(1000L, (long) (song.lengthSeconds() * 1000L) + 1000L);
        } catch (Exception e) {
            HorizonUtils.LOGGER.warn("Не удалось воспроизвести пластинку {}", song.id(), e);
            clear();
        }
    }

    public static void stop(MinecraftClient client) {
        if (current != null && client != null && client.getSoundManager() != null) {
            client.getSoundManager().stop(current);
        }
        clear();
    }

    /** Играет ли сейчас пластинка. */
    public static boolean isPlaying(MinecraftClient client) {
        if (current == null) return false;
        long now = System.currentTimeMillis();
        if (now >= endTime) {
            clear();
            return false;
        }
        // Если звук так и не начался (нет ресурсов/звука) — не показываем «играет» вечно
        if (now - startedAt > 2500L && client != null && client.getSoundManager() != null
                && !client.getSoundManager().isPlaying(current)) {
            clear();
            return false;
        }
        return true;
    }

    public static boolean isCurrent(Identifier id) {
        return current != null && id != null && id.equals(currentId);
    }

    public static String getCurrentTitle() {
        return currentTitle;
    }

    private static void clear() {
        current = null;
        currentId = null;
        currentTitle = "";
        startedAt = 0;
        endTime = 0;
    }

    /** Звук без затухания по расстоянию — слышно одинаково в любой точке мира. */
    private static final class RecordSoundInstance extends AbstractSoundInstance {
        private RecordSoundInstance(SoundEvent sound) {
            super(sound, SoundCategory.RECORDS, SoundInstance.createRandom());
            this.volume = 1.0f;
            this.pitch = 1.0f;
            this.attenuationType = SoundInstance.AttenuationType.NONE;
            this.relative = true;
            this.repeat = false;
        }
    }
}
