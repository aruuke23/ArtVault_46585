package com.example.artvault.repository;

import android.content.Context;
import com.example.artvault.model.Artwork;
import com.example.artvault.model.Museum;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ArtVaultRepository {

    // Данные хранятся здесь — в памяти приложения
    private final List<Museum> museums = new ArrayList<>();
    private final List<Artwork> artworks = new ArrayList<>();

    // Конструктор читает оба JSON файла из assets
    public ArtVaultRepository(Context context) {
        loadMuseums(context);
        loadArtworks(context);
    }

    // ─── Музеи ───────────────────────────────

    public List<Museum> getAllMuseums() {
        return museums;
    }

    public Museum getMuseumById(int id) {
        for (Museum m : museums)
            if (m.getId() == id) return m;
        return null;
    }

    public List<Museum> getFavoriteMuseums() {
        List<Museum> result = new ArrayList<>();
        for (Museum m : museums)
            if (m.isFavorite()) result.add(m);
        return result;
    }

    public List<Museum> searchMuseums(String query) {
        List<Museum> result = new ArrayList<>();
        String q = query.toLowerCase();
        for (Museum m : museums)
            if (m.getName().toLowerCase().contains(q)
                    || m.getCity().toLowerCase().contains(q))
                result.add(m);
        return result;
    }

    public void toggleMuseumFavorite(int id) {
        for (Museum m : museums)
            if (m.getId() == id) {
                m.setFavorite(!m.isFavorite());
                break;
            }
    }

    // ─── Картины ─────────────────────────────

    public List<Artwork> getAllArtworks() {
        return artworks;
    }

    public Artwork getArtworkById(int id) {
        for (Artwork a : artworks)
            if (a.getId() == id) return a;
        return null;
    }

    public List<Artwork> getArtworksByMuseum(int museumId) {
        List<Artwork> result = new ArrayList<>();
        for (Artwork a : artworks)
            if (a.getMuseumId() == museumId) result.add(a);
        return result;
    }

    public Artwork getDailyArtwork() {
        for (Artwork a : artworks)
            if (a.isDailyArt()) return a;
        return artworks.isEmpty() ? null : artworks.get(0);
    }

    public List<Artwork> getFavoriteArtworks() {
        List<Artwork> result = new ArrayList<>();
        for (Artwork a : artworks)
            if (a.isFavorite()) result.add(a);
        return result;
    }

    public List<Artwork> searchArtworks(String query) {
        List<Artwork> result = new ArrayList<>();
        String q = query.toLowerCase();
        for (Artwork a : artworks)
            if (a.getTitle().toLowerCase().contains(q)
                    || a.getArtist().toLowerCase().contains(q)
                    || a.getStyle().toLowerCase().contains(q))
                result.add(a);
        return result;
    }

    public void toggleArtworkFavorite(int id) {
        for (Artwork a : artworks)
            if (a.getId() == id) {
                a.setFavorite(!a.isFavorite());
                break;
            }
    }

    // ─── Чтение JSON из assets ────────────────

    private void loadMuseums(Context context) {
        try {
            String json = readAsset(context, "museums.json");
            JSONArray arr = new JSONObject(json).getJSONArray("museums");
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Museum m = new Museum();
                m.setId(o.getInt("id"));
                m.setName(o.getString("name"));
                m.setCity(o.getString("city"));
                m.setCountry(o.getString("country"));
                m.setDescription(o.getString("description"));
                m.setArtworksCount(o.getInt("artworksCount"));
                m.setVisitorsYear(o.getInt("visitorsYear"));
                m.setFoundedYear(o.getInt("foundedYear"));
                m.setEmoji(o.getString("emoji"));
                m.setFavorite(false);
                museums.add(m);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadArtworks(Context context) {
        try {
            String json = readAsset(context, "artworks.json");
            JSONArray arr = new JSONObject(json).getJSONArray("artworks");
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Artwork a = new Artwork();
                a.setId(o.getInt("id"));
                a.setTitle(o.getString("title"));
                a.setArtist(o.getString("artist"));
                a.setYear(o.getInt("year"));
                a.setTechnique(o.getString("technique"));
                a.setDimensions(o.getString("dimensions"));
                a.setStyle(o.getString("style"));
                a.setDescription(o.getString("description"));
                a.setEmoji(o.getString("emoji"));
                a.setMuseumId(o.getInt("museumId"));
                a.setDailyArt(o.getBoolean("isDailyArt"));
                a.setFavorite(o.getBoolean("isFavorite"));
                artworks.add(a);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Читает файл из assets в строку
    private String readAsset(Context context, String fileName) throws Exception {
        InputStream is = context.getAssets().open(fileName);
        byte[] bytes = new byte[is.available()];
        is.read(bytes);
        is.close();
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
