package com.horizonutils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

/** Настройки музыки: повтор и плейлисты. Хранятся в config/horizon-utils-music.json. */
public final class MusicConfig {
    public static class Playlist {
        public String name = "";
        public List<String> songs = new ArrayList<>();

        public Playlist() {}

        public Playlist(String name) {
            this.name = name;
        }
    }

    private static class Data {
        boolean repeat = false;
        List<Playlist> playlists = new ArrayList<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "horizon-utils-music.json");
    private static Data data = new Data();

    private MusicConfig() {}

    public static void load() {
        if (!FILE.exists()) return;
        try (FileReader reader = new FileReader(FILE)) {
            Data loaded = GSON.fromJson(reader, Data.class);
            if (loaded != null) {
                if (loaded.playlists == null) loaded.playlists = new ArrayList<>();
                for (Playlist playlist : loaded.playlists) {
                    if (playlist == null) continue;
                    if (playlist.name == null) playlist.name = "";
                    if (playlist.songs == null) playlist.songs = new ArrayList<>();
                }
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

    public static boolean isRepeat() { return data.repeat; }

    public static void toggleRepeat() {
        data.repeat = !data.repeat;
        save();
    }

    public static List<Playlist> getPlaylists() { return data.playlists; }

    public static Playlist getPlaylist(int index) {
        if (index < 0 || index >= data.playlists.size()) return null;
        return data.playlists.get(index);
    }

    public static void addPlaylist(String name, List<String> songs) {
        Playlist playlist = new Playlist(name);
        playlist.songs.addAll(songs);
        data.playlists.add(playlist);
        save();
    }

    public static void updatePlaylist(int index, String name, List<String> songs) {
        Playlist playlist = getPlaylist(index);
        if (playlist == null) return;
        playlist.name = name;
        playlist.songs.clear();
        playlist.songs.addAll(songs);
        save();
    }

    public static void removePlaylist(int index) {
        if (index < 0 || index >= data.playlists.size()) return;
        data.playlists.remove(index);
        save();
    }
}
