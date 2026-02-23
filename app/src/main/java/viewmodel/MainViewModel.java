package com.example.artvault.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import android.os.AsyncTask;

import com.example.artvault.database.AppDatabase;
import com.example.artvault.database.FavoriteArtwork;
import com.example.artvault.database.FavoriteMuseum;
import com.example.artvault.database.FavoriteArtist;
import com.example.artvault.model.Artwork;
import com.example.artvault.model.Museum;
import com.example.artvault.model.Artist;
import com.example.artvault.repository.ArtVaultRepository;

import java.util.List;
import java.util.ArrayList;

public class MainViewModel extends AndroidViewModel {

    private final ArtVaultRepository repo;
    private final AppDatabase database;

    private final MutableLiveData<List<Museum>> museumsLive = new MutableLiveData<>();
    private final MutableLiveData<List<Artwork>> artworksLive = new MutableLiveData<>();
    private final MutableLiveData<List<Artist>> artistsLive = new MutableLiveData<>();
    private final MutableLiveData<Artwork> dailyArtLive = new MutableLiveData<>();

    private final MutableLiveData<List<FavoriteArtwork>> favoriteArtworksLive = new MutableLiveData<>();
    private final MutableLiveData<List<FavoriteMuseum>> favoriteMuseumsLive = new MutableLiveData<>();
    private final MutableLiveData<List<FavoriteArtist>> favoriteArtistsLive = new MutableLiveData<>();

    private final MutableLiveData<List<Artwork>> searchArtworksLive = new MutableLiveData<>();
    private final MutableLiveData<List<Museum>> searchMuseumsLive = new MutableLiveData<>();
    private final MutableLiveData<List<Artist>> searchArtistsLive = new MutableLiveData<>();

    public MainViewModel(Application app) {
        super(app);
        repo = new ArtVaultRepository(app);
        database = AppDatabase.getInstance(app);
        refreshAll();
        loadFavorites();
    }

    private void refreshAll() {
        museumsLive.setValue(repo.getAllMuseums());
        artworksLive.setValue(repo.getAllArtworks());
        artistsLive.setValue(repo.getAllArtists());
        dailyArtLive.setValue(repo.getDailyArtwork());
    }

    private void loadFavorites() {
        new LoadFavoritesTask().execute();
    }

    private class LoadFavoritesTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            try {
                favoriteArtworksLive.postValue(database.favoriteDao().getAllFavoriteArtworks());
                favoriteMuseumsLive.postValue(database.favoriteDao().getAllFavoriteMuseums());
                favoriteArtistsLive.postValue(database.favoriteDao().getAllFavoriteArtists());
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }
    }

    // Getters
    public LiveData<List<Museum>> getMuseums() {
        return museumsLive;
    }

    public LiveData<List<Artwork>> getArtworks() {
        return artworksLive;
    }

    public LiveData<List<Artist>> getArtists() {
        return artistsLive;
    }

    public LiveData<Artwork> getDailyArtwork() {
        return dailyArtLive;
    }

    public LiveData<List<FavoriteArtwork>> getFavoriteArtworks() {
        return favoriteArtworksLive;
    }

    public LiveData<List<FavoriteMuseum>> getFavoriteMuseums() {
        return favoriteMuseumsLive;
    }

    public LiveData<List<FavoriteArtist>> getFavoriteArtists() {
        return favoriteArtistsLive;
    }

    public LiveData<List<Artwork>> getSearchArtworks() {
        return searchArtworksLive;
    }

    public LiveData<List<Museum>> getSearchMuseums() {
        return searchMuseumsLive;
    }

    public LiveData<List<Artist>> getSearchArtists() {
        return searchArtistsLive;
    }

    public Museum getMuseumById(int id) {
        return repo.getMuseumById(id);
    }

    public Artwork getArtworkById(int id) {
        return repo.getArtworkById(id);
    }

    public Artist getArtistById(int id) {
        return repo.getArtistById(id);
    }

    public Artist getArtistByName(String name) {
        return repo.getArtistByName(name);
    }

    public List<Artwork> getArtworksByMuseum(int museumId) {
        return repo.getArtworksByMuseum(museumId);
    }

    public List<Artwork> getArtworksByArtist(String artistName) {
        return repo.getArtworksByArtist(artistName);
    }

    public void search(String query) {
        if (query == null || query.trim().isEmpty()) {
            searchArtworksLive.setValue(new ArrayList<>());
            searchMuseumsLive.setValue(new ArrayList<>());
            searchArtistsLive.setValue(new ArrayList<>());
        } else {
            searchArtworksLive.setValue(repo.searchArtworks(query));
            searchMuseumsLive.setValue(repo.searchMuseums(query));
            searchArtistsLive.setValue(repo.searchArtists(query));
        }
    }

    public void toggleArtworkFavorite(Artwork artwork) {
        if (artwork == null) return;

        boolean newFavoriteState = !artwork.isFavorite();
        artwork.setFavorite(newFavoriteState);
        new ToggleArtworkFavoriteTask().execute(artwork);
    }

    private class ToggleArtworkFavoriteTask extends AsyncTask<Artwork, Void, Void> {
        @Override
        protected Void doInBackground(Artwork... params) {
            try {
                Artwork artwork = params[0];

                if (artwork.isFavorite()) {
                    // Добавляем в избранное
                    FavoriteArtwork fav = new FavoriteArtwork(
                            artwork.getId(),
                            artwork.getTitle(),
                            artwork.getArtist(),
                            artwork.getYear(),
                            artwork.getImageUrl(),
                            artwork.getMuseumId()
                    );
                    database.favoriteDao().insertArtwork(fav);
                } else {
                    // Удаляем из избранного
                    database.favoriteDao().deleteArtworkById(artwork.getId());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            loadFavorites();
            // Обновляем список картин, чтобы обновить иконки избранного
            artworksLive.setValue(repo.getAllArtworks());
        }
    }

    public void toggleMuseumFavorite(Museum museum) {
        if (museum == null) return;

        boolean newFavoriteState = !museum.isFavorite();
        museum.setFavorite(newFavoriteState);
        new ToggleMuseumFavoriteTask().execute(museum);
    }

    private class ToggleMuseumFavoriteTask extends AsyncTask<Museum, Void, Void> {
        @Override
        protected Void doInBackground(Museum... params) {
            try {
                Museum museum = params[0];

                if (museum.isFavorite()) {
                    // Добавляем в избранное
                    FavoriteMuseum fav = new FavoriteMuseum(
                            museum.getId(),
                            museum.getName(),
                            museum.getCity(),
                            museum.getCountry(),
                            museum.getMuseumImageUrl(),
                            museum.getFoundedYear()
                    );
                    database.favoriteDao().insertMuseum(fav);
                } else {
                    // Удаляем из избранного
                    database.favoriteDao().deleteMuseumById(museum.getId());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            loadFavorites();
            // Обновляем список музеев
            museumsLive.setValue(repo.getAllMuseums());
        }
    }

    public void toggleArtistFavorite(Artist artist) {
        if (artist == null) return;

        boolean newFavoriteState = !artist.isFavorite();
        artist.setFavorite(newFavoriteState);
        new ToggleArtistFavoriteTask().execute(artist);
    }

    private class ToggleArtistFavoriteTask extends AsyncTask<Artist, Void, Void> {
        @Override
        protected Void doInBackground(Artist... params) {
            try {
                Artist artist = params[0];

                if (artist.isFavorite()) {
                    // Добавляем в избранное
                    FavoriteArtist fav = new FavoriteArtist(
                            artist.getName(),
                            artist.getNationality(),
                            artist.getBirthYear(),
                            artist.getDeathYear(),
                            artist.getPortraitUrl(),
                            artist.getDescription()
                    );
                    database.favoriteDao().insertArtist(fav);
                } else {
                    // Удаляем из избранного
                    List<FavoriteArtist> all = database.favoriteDao().getAllFavoriteArtists();
                    for (FavoriteArtist a : all) {
                        if (a.getName().equals(artist.getName())) {
                            database.favoriteDao().deleteArtist(a);
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            loadFavorites();
            // Обновляем список художников
            artistsLive.setValue(repo.getAllArtists());
        }
    }

    // Метод для обновления данных
    public void refreshData() {
        refreshAll();
        loadFavorites();
    }
}