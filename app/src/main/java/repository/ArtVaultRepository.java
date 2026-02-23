package com.example.artvault.repository;

import android.content.Context;
import android.util.Log;

import com.example.artvault.model.Artwork;
import com.example.artvault.model.Museum;
import com.example.artvault.model.Artist;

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
    private final List<Artist> artists = new ArrayList<>();

    public ArtVaultRepository(Context context) {
        loadMuseums(context);
        loadArtworks(context);
        loadArtists(context);
    }

    // Museums methods (как было)
    public List<Museum> getAllMuseums() {
        return new ArrayList<>(museums);
    }

    public Museum getMuseumById(int id) {
        for (Museum m : museums) {
            if (m.getId() == id) return m;
        }
        return null;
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

    // Artworks methods (как было)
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

    // НОВЫЙ МЕТОД: получить картины по художнику
    public List<Artwork> getArtworksByArtist(String artistName) {
        List<Artwork> result = new ArrayList<>();
        String q = artistName.toLowerCase().trim();
        for (Artwork a : artworks) {
            if (a.getArtist().toLowerCase().contains(q)) {
                result.add(a);
            }
        }
        return result;
    }

    // Artists methods
    public List<Artist> getAllArtists() {
        return new ArrayList<>(artists);
    }

    public Artist getArtistById(int id) {
        for (Artist a : artists) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    public Artist getArtistByName(String name) {
        for (Artist a : artists) {
            if (a.getName().equalsIgnoreCase(name)) return a;
        }
        return null;
    }

    public List<Artist> searchArtists(String query) {
        List<Artist> result = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAllArtists();
        }
        String q = query.toLowerCase().trim();
        for (Artist a : artists) {
            if (a.getName().toLowerCase().contains(q)
                    || a.getNationality().toLowerCase().contains(q)) {
                result.add(a);
            }
        }
        return result;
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
                m.setMuseumImageUrl(o.optString("museumImageUrl", ""));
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
                a.setImageUrl(o.optString("imageUrl", ""));
                a.setDailyArt(o.optBoolean("isDailyArt", false));
                a.setFavorite(false);

                artworks.add(a);
            }
            Log.d(TAG, "Загружено картин: " + artworks.size());
        } catch (Exception e) {
            Log.e(TAG, "Ошибка загрузки картин", e);
        }
    }

    private void loadArtists(Context context) {
        try {
            String json = readAsset(context, "artists.json");
            JSONArray arr = new JSONArray(json);

            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Artist a = new Artist(
                        o.getInt("id"),
                        o.getString("name"),
                        o.getString("nationality"),
                        o.getString("birthYear"),
                        o.getString("deathYear"),
                        o.optString("portraitUrl", ""),
                        o.optString("description", "")
                );
                a.setFavorite(false);
                artists.add(a);
            }
            Log.d(TAG, "Загружено художников: " + artists.size());
        } catch (Exception e) {
            Log.e(TAG, "Ошибка загрузки художников", e);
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