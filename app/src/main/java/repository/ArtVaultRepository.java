package com.example.artvault.repository;

import android.content.Context;
import android.util.Log;

import com.example.artvault.model.Artwork;
import com.example.artvault.model.Museum;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ArtVaultRepository {
    private static final String TAG = "ArtVaultRepository";
    private final List<Museum> museums = new ArrayList<>();
    private final List<Artwork> artworks = new ArrayList<>();

    public ArtVaultRepository(Context context) {
        loadMuseums(context);
        loadArtworks(context);
    }

    public List<Museum> getAllMuseums() {
        return new ArrayList<>(museums);
    }

    public Museum getMuseumById(int id) {
        for (Museum m : museums) {
            if (m.getId() == id) return m;
        }
        return null;
    }

    public List<Museum> getFavoriteMuseums() {
        List<Museum> result = new ArrayList<>();
        for (Museum m : museums) {
            if (m.isFavorite()) result.add(m);
        }
        return result;
    }

    public List<Museum> searchMuseums(String query) {
        List<Museum> result = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAllMuseums();
        }
        String q = query.toLowerCase().trim();
        for (Museum m : museums) {
            if (m.getName().toLowerCase().contains(q)
                    || m.getCity().toLowerCase().contains(q)
                    || m.getCountry().toLowerCase().contains(q)) {
                result.add(m);
            }
        }
        return result;
    }

    public void toggleMuseumFavorite(int id) {
        for (Museum m : museums) {
            if (m.getId() == id) {
                m.setFavorite(!m.isFavorite());
                break;
            }
        }
    }

    public List<Artwork> getAllArtworks() {
        return new ArrayList<>(artworks);
    }

    public Artwork getArtworkById(int id) {
        for (Artwork a : artworks) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    public List<Artwork> getArtworksByMuseum(int museumId) {
        List<Artwork> result = new ArrayList<>();
        for (Artwork a : artworks) {
            if (a.getMuseumId() == museumId) result.add(a);
        }
        return result;
    }

    public Artwork getDailyArtwork() {
        for (Artwork a : artworks) {
            if (a.isDailyArt()) return a;
        }
        return artworks.isEmpty() ? null : artworks.get(0);
    }

    public List<Artwork> getFavoriteArtworks() {
        List<Artwork> result = new ArrayList<>();
        for (Artwork a : artworks) {
            if (a.isFavorite()) result.add(a);
        }
        return result;
    }

    public List<Artwork> searchArtworks(String query) {
        List<Artwork> result = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAllArtworks();
        }
        String q = query.toLowerCase().trim();
        for (Artwork a : artworks) {
            if (a.getTitle().toLowerCase().contains(q)
                    || a.getArtist().toLowerCase().contains(q)
                    || a.getStyle().toLowerCase().contains(q)) {
                result.add(a);
            }
        }
        return result;
    }

    public void toggleArtworkFavorite(int id) {
        for (Artwork a : artworks) {
            if (a.getId() == id) {
                a.setFavorite(!a.isFavorite());
                break;
            }
        }
    }

    private void loadMuseums(Context context) {
        try {
            String json = readAsset(context, "museums.json");
            JSONObject root = new JSONObject(json);
            JSONArray arr = root.getJSONArray("museums");

            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Museum m = new Museum();
                m.setId(o.getInt("id"));
                m.setName(o.getString("name"));
                m.setCity(o.getString("city"));
                m.setCountry(o.getString("country"));
                m.setDescription(o.optString("description", ""));
                m.setArtworksCount(o.optInt("artworksCount", 0));
                m.setVisitorsYear(o.optInt("visitorsYear", 0));
                m.setFoundedYear(o.optInt("foundedYear", 0));
                m.setEmoji(o.optString("emoji", "🏛️"));
                m.setMuseumImageUrl(o.optString("museumImageUrl", "")); // ДОБАВЛЕНО
                m.setFavorite(false);
                museums.add(m);
            }
            Log.d(TAG, "Загружено музеев: " + museums.size());
        } catch (Exception e) {
            Log.e(TAG, "Ошибка загрузки музеев", e);
        }
    }

    private void loadArtworks(Context context) {
        try {
            String json = readAsset(context, "artworks.json");
            JSONArray arr = new JSONArray(json);

            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Artwork a = new Artwork();

                a.setId(o.getInt("id"));
                a.setTitle(o.getString("title"));
                a.setArtist(o.getString("artist"));
                a.setYear(o.getInt("year"));
                a.setTechnique(o.optString("technique", ""));
                a.setDimensions(o.optString("dimensions", ""));
                a.setStyle(o.optString("style", ""));
                a.setDescription(o.optString("description", ""));
                a.setEmoji(o.optString("emoji", "🎨"));
                a.setMuseumId(o.getInt("museumId"));
                a.setImageUrl(o.optString("imageUrl", "")); // СВОЕ изображение
                a.setDailyArt(o.optBoolean("isDailyArt", false));
                a.setFavorite(o.optBoolean("isFavorite", false));

                artworks.add(a);
            }
            Log.d(TAG, "Загружено картин: " + artworks.size());
        } catch (Exception e) {
            Log.e(TAG, "Ошибка загрузки картин", e);
        }
    }

    private String readAsset(Context context, String fileName) throws Exception {
        InputStream is = context.getAssets().open(fileName);
        byte[] bytes = new byte[is.available()];
        is.read(bytes);
        is.close();
        return new String(bytes, StandardCharsets.UTF_8);
    }
}