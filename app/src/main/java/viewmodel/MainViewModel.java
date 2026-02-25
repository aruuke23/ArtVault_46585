package com.example.artvault.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import android.os.AsyncTask;
import android.util.Log;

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

    private static final String TAG = "MainViewModel";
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

    // Добавленные LiveData для достижений
    private final MutableLiveData<Boolean> collectorAchievement = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> researcherAchievement = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> expertAchievement = new MutableLiveData<>(false);

    public MainViewModel(Application app) {
        super(app);
        Log.d(TAG, "MainViewModel создан");
        repo = new ArtVaultRepository(app);
        database = AppDatabase.getInstance(app);
        refreshAll();
        loadFavorites();
    }

    private void refreshAll() {
        Log.d(TAG, "Обновление всех данных");
        museumsLive.setValue(repo.getAllMuseums());
        artworksLive.setValue(repo.getAllArtworks());
        artistsLive.setValue(repo.getAllArtists());
        dailyArtLive.setValue(repo.getDailyArtwork());

        Log.d(TAG, "Загружено музеев: " + (repo.getAllMuseums() != null ? repo.getAllMuseums().size() : 0));
        Log.d(TAG, "Загружено картин: " + (repo.getAllArtworks() != null ? repo.getAllArtworks().size() : 0));
        Log.d(TAG, "Загружено художников: " + (repo.getAllArtists() != null ? repo.getAllArtists().size() : 0));
    }

    private void loadFavorites() {
        new LoadFavoritesTask().execute();
    }

    private class LoadFavoritesTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            try {
                List<FavoriteArtwork> favArtworks = database.favoriteDao().getAllFavoriteArtworks();
                List<FavoriteMuseum> favMuseums = database.favoriteDao().getAllFavoriteMuseums();
                List<FavoriteArtist> favArtists = database.favoriteDao().getAllFavoriteArtists();

                favoriteArtworksLive.postValue(favArtworks);
                favoriteMuseumsLive.postValue(favMuseums);
                favoriteArtistsLive.postValue(favArtists);

                Log.d(TAG, "Загружено избранных картин: " + (favArtworks != null ? favArtworks.size() : 0));
            } catch (Exception e) {
                Log.e(TAG, "Ошибка загрузки избранного", e);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            checkAchievements(); // Проверяем достижения после загрузки избранного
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

    // Getters для достижений
    public LiveData<Boolean> getCollectorAchievement() {
        return collectorAchievement;
    }

    public LiveData<Boolean> getResearcherAchievement() {
        return researcherAchievement;
    }

    public LiveData<Boolean> getExpertAchievement() {
        return expertAchievement;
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
        Log.d(TAG, "Поисковый запрос: '" + query + "'");

        if (query == null || query.trim().isEmpty()) {
            Log.d(TAG, "Пустой запрос, очищаем результаты");
            searchArtworksLive.setValue(new ArrayList<>());
            searchMuseumsLive.setValue(new ArrayList<>());
            searchArtistsLive.setValue(new ArrayList<>());
        } else {
            List<Artwork> artworks = repo.searchArtworks(query);
            List<Museum> museums = repo.searchMuseums(query);
            List<Artist> artists = repo.searchArtists(query);

            Log.d(TAG, "Найдено картин: " + artworks.size());
            Log.d(TAG, "Найдено музеев: " + museums.size());
            Log.d(TAG, "Найдено художников: " + artists.size());

            searchArtworksLive.setValue(artworks);
            searchMuseumsLive.setValue(museums);
            searchArtistsLive.setValue(artists);
        }
    }

    public void toggleArtworkFavorite(Artwork artwork) {
        if (artwork == null) return;

        boolean newFavoriteState = !artwork.isFavorite();
        artwork.setFavorite(newFavoriteState);
        Log.d(TAG, "Переключение избранного для картины: " + artwork.getTitle() + " -> " + newFavoriteState);
        new ToggleArtworkFavoriteTask().execute(artwork);
    }

    private class ToggleArtworkFavoriteTask extends AsyncTask<Artwork, Void, Void> {
        @Override
        protected Void doInBackground(Artwork... params) {
            try {
                Artwork artwork = params[0];

                if (artwork.isFavorite()) {
                    FavoriteArtwork fav = new FavoriteArtwork(
                            artwork.getId(),
                            artwork.getTitle(),
                            artwork.getArtist(),
                            artwork.getYear(),
                            artwork.getImageUrl(),
                            artwork.getMuseumId()
                    );
                    database.favoriteDao().insertArtwork(fav);
                    Log.d(TAG, "Картина добавлена в избранное: " + artwork.getTitle());
                } else {
                    database.favoriteDao().deleteArtworkById(artwork.getId());
                    Log.d(TAG, "Картина удалена из избранного: " + artwork.getTitle());
                }
            } catch (Exception e) {
                Log.e(TAG, "Ошибка при переключении избранного для картины", e);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            loadFavorites();
            artworksLive.setValue(repo.getAllArtworks());
            checkAchievements(); // Проверяем достижения после изменения избранного
        }
    }

    public void toggleMuseumFavorite(Museum museum) {
        if (museum == null) return;

        boolean newFavoriteState = !museum.isFavorite();
        museum.setFavorite(newFavoriteState);
        Log.d(TAG, "Переключение избранного для музея: " + museum.getName() + " -> " + newFavoriteState);
        new ToggleMuseumFavoriteTask().execute(museum);
    }

    private class ToggleMuseumFavoriteTask extends AsyncTask<Museum, Void, Void> {
        @Override
        protected Void doInBackground(Museum... params) {
            try {
                Museum museum = params[0];

                if (museum.isFavorite()) {
                    FavoriteMuseum fav = new FavoriteMuseum(
                            museum.getId(),
                            museum.getName(),
                            museum.getCity(),
                            museum.getCountry(),
                            museum.getMuseumImageUrl(),
                            museum.getFoundedYear()
                    );
                    database.favoriteDao().insertMuseum(fav);
                    Log.d(TAG, "Музей добавлен в избранное: " + museum.getName());
                } else {
                    database.favoriteDao().deleteMuseumById(museum.getId());
                    Log.d(TAG, "Музей удален из избранного: " + museum.getName());
                }
            } catch (Exception e) {
                Log.e(TAG, "Ошибка при переключении избранного для музея", e);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            loadFavorites();
            museumsLive.setValue(repo.getAllMuseums());
            checkAchievements(); // Проверяем достижения после изменения избранного
        }
    }

    public void toggleArtistFavorite(Artist artist) {
        if (artist == null) return;

        boolean newFavoriteState = !artist.isFavorite();
        artist.setFavorite(newFavoriteState);
        Log.d(TAG, "Переключение избранного для художника: " + artist.getName() + " -> " + newFavoriteState);
        new ToggleArtistFavoriteTask().execute(artist);
    }

    private class ToggleArtistFavoriteTask extends AsyncTask<Artist, Void, Void> {
        @Override
        protected Void doInBackground(Artist... params) {
            try {
                Artist artist = params[0];

                if (artist.isFavorite()) {
                    FavoriteArtist fav = new FavoriteArtist(
                            artist.getName(),
                            artist.getNationality(),
                            artist.getBirthYear(),
                            artist.getDeathYear(),
                            artist.getPortraitUrl(),
                            artist.getDescription()
                    );
                    database.favoriteDao().insertArtist(fav);
                    Log.d(TAG, "Художник добавлен в избранное: " + artist.getName());
                } else {
                    List<FavoriteArtist> all = database.favoriteDao().getAllFavoriteArtists();
                    for (FavoriteArtist a : all) {
                        if (a.getName().equals(artist.getName())) {
                            database.favoriteDao().deleteArtist(a);
                            Log.d(TAG, "Художник удален из избранного: " + artist.getName());
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Ошибка при переключении избранного для художника", e);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            loadFavorites();
            artistsLive.setValue(repo.getAllArtists());
            checkAchievements(); // Проверяем достижения после изменения избранного
        }
    }

    public void refreshData() {
        refreshAll();
        loadFavorites();
    }

    // Метод для проверки достижений
    private void checkAchievements() {
        new CheckAchievementsTask().execute();
    }

    private class CheckAchievementsTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            try {
                int artworksCount = database.favoriteDao().getAllFavoriteArtworks().size();
                int museumsCount = database.favoriteDao().getAllFavoriteMuseums().size();
                int artistsCount = database.favoriteDao().getAllFavoriteArtists().size();

                Log.d(TAG, "Проверка достижений: Картин=" + artworksCount +
                        ", Музеев=" + museumsCount + ", Художников=" + artistsCount);

                // Коллекционер: 5 картин
                collectorAchievement.postValue(artworksCount >= 5);

                // Исследователь: 5 музеев (ИЗМЕНЕНО С 3 НА 5)
                researcherAchievement.postValue(museumsCount >= 5);

                // Знаток: 5 художников (ИЗМЕНЕНО С 3 НА 5)
                expertAchievement.postValue(artistsCount >= 5);

            } catch (Exception e) {
                Log.e(TAG, "Ошибка проверки достижений", e);
            }
            return null;
        }
    }
}