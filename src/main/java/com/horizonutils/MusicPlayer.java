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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Клиентский проигрыватель пластинок.
 * Звук слышит только сам игрок: это локальное воспроизведение, без сервера.
 * Умеет играть одиночный трек, плейлист и повторять очередь.
 */
public final class MusicPlayer {
    /** Одна пластинка из реестра JukeboxSong. */
    public record Song(Identifier id, Text title, float lengthSeconds, RegistryEntry<SoundEvent> sound) {}

    private static SoundInstance current;
    private static Identifier currentId;
    private static String currentTitle = "";
    private static long startedAt;
    private static long endTime;

    // Очередь воспроизведения: один трек или плейлист
    private static final List<Song> queue = new ArrayList<>();
    private static int queueIndex = 0;
    private static String playlistName = null;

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
        playSong(client, song);
    }

    /** Играет одну пластинку (без плейлиста). */
    public static void playSong(MinecraftClient client, Song song) {
        stop(client);
        queue.clear();
        queue.add(song);
        queueIndex = 0;
        playlistName = null;
        startSound(client, song);
    }

    /** Играет плейлист с первой доступной пластинки. */
    public static void playPlaylist(MinecraftClient client, MusicConfig.Playlist playlist) {
        List<Song> songs = resolveSongs(client, playlist);
        if (songs.isEmpty()) return;
        stop(client);
        queue.clear();
        queue.addAll(songs);
        queueIndex = 0;
        playlistName = playlist.name;
        startSound(client, queue.get(0));
    }

    /** Переводит песни плейлиста в объекты текущего мира, пропуская отсутствующие. */
    public static List<Song> resolveSongs(MinecraftClient client, MusicConfig.Playlist playlist) {
        List<Song> result = new ArrayList<>();
        if (playlist == null) return result;

        Map<String, Song> byId = new HashMap<>();
        for (Song song : getSongs(client)) byId.put(song.id().toString(), song);

        for (String id : playlist.songs) {
            Song song = byId.get(id);
            if (song != null) result.add(song);
        }
        return result;
    }

    /** Вызывается каждый клиентский тик: переключает треки и повторяет очередь. */
    public static void tick(MinecraftClient client) {
        if (current == null) return;
        if (client == null || client.player == null) {
            stop(client);
            return;
        }
        if (!hasFinished(client)) return;

        // Трек закончился: следующий по очереди, повтор или стоп
        // Старый звук гасим явно — на случай, если он длиннее заявленной длины
        if (client.getSoundManager() != null && current != null) {
            client.getSoundManager().stop(current);
        }

        if (queueIndex + 1 < queue.size()) {
            queueIndex++;
            startSound(client, queue.get(queueIndex));
        } else if (MusicConfig.isRepeat() && !queue.isEmpty()) {
            queueIndex = 0;
            startSound(client, queue.get(0));
        } else {
            String finishedPlaylist = playlistName;
            clearAll();
            if (finishedPlaylist != null) {
                Notifications.show("Плейлист «" + finishedPlaylist + "» закончился");
            }
        }
    }

    public static void stop(MinecraftClient client) {
        if (current != null && client != null && client.getSoundManager() != null) {
            client.getSoundManager().stop(current);
        }
        clearAll();
    }

    /** Играет ли сейчас пластинка. */
    public static boolean isPlaying(MinecraftClient client) {
        return current != null && !hasFinished(client);
    }

    /**
     * Трек закончился? Учитываем и расчётное время, и фактическую остановку звука:
     * звук часто обрывается чуть раньше endTime, и раньше это «съедало» повтор.
     */
    private static boolean hasFinished(MinecraftClient client) {
        if (current == null) return true;
        long now = System.currentTimeMillis();
        if (now >= endTime) return true;
        return now - startedAt > 2500L
                && client != null && client.getSoundManager() != null
                && !client.getSoundManager().isPlaying(current);
    }

    public static boolean isCurrent(Identifier id) {
        return current != null && id != null && id.equals(currentId);
    }

    public static String getCurrentTitle() {
        return currentTitle;
    }

    /** Идентификатор играющей пластинки или null. */
    public static Identifier getCurrentId() {
        return currentId;
    }

    /** Название играющего плейлиста или null для одиночного трека. */
    public static String getPlaylistName() {
        return playlistName;
    }

    /** Позиция в очереди, начиная с 1. */
    public static int getQueuePosition() {
        return queue.isEmpty() ? 0 : queueIndex + 1;
    }

    public static int getQueueSize() {
        return queue.size();
    }

    private static void startSound(MinecraftClient client, Song song) {
        if (client == null || client.player == null || client.getSoundManager() == null) return;
        if (!song.sound().hasKeyAndValue()) {
            HorizonUtils.LOGGER.warn("У пластинки {} нет звука", song.id());
            clearAll();
            return;
        }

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
            clearAll();
        }
    }

    private static void clearAll() {
        current = null;
        currentId = null;
        currentTitle = "";
        startedAt = 0;
        endTime = 0;
        queue.clear();
        queueIndex = 0;
        playlistName = null;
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
