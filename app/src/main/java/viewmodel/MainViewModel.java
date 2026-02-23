package com.example.artvault.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.artvault.model.Artwork;
import com.example.artvault.model.Museum;
import com.example.artvault.repository.ArtVaultRepository;
import java.util.List;

public class MainViewModel extends AndroidViewModel {

    private final ArtVaultRepository repo;
    private final MutableLiveData<List<Museum>> museumsLive = new MutableLiveData<>();
    private final MutableLiveData<List<Artwork>> artworksLive = new MutableLiveData<>();
    private final MutableLiveData<Artwork> dailyArtLive = new MutableLiveData<>();
    private final MutableLiveData<List<Museum>> favoriteMuseumsLive = new MutableLiveData<>();
    private final MutableLiveData<List<Artwork>> favoriteArtworksLive = new MutableLiveData<>();

    public MainViewModel(Application app) {
        super(app);
        repo = new ArtVaultRepository(app);
        refreshAll();
    }

    private void refreshAll() {
        museumsLive.setValue(repo.getAllMuseums());
        artworksLive.setValue(repo.getAllArtworks());
        dailyArtLive.setValue(repo.getDailyArtwork());
        favoriteMuseumsLive.setValue(repo.getFavoriteMuseums());
        favoriteArtworksLive.setValue(repo.getFavoriteArtworks());
    }

    public LiveData<List<Museum>> getMuseums() { return museumsLive; }
    public LiveData<List<Artwork>> getArtworks() { return artworksLive; }
    public LiveData<Artwork> getDailyArtwork() { return dailyArtLive; }
    public LiveData<List<Museum>> getFavoriteMuseums() { return favoriteMuseumsLive; }
    public LiveData<List<Artwork>> getFavoriteArtworks() { return favoriteArtworksLive; }

    public Museum getMuseumById(int id) { return repo.getMuseumById(id); }
    public Artwork getArtworkById(int id) { return repo.getArtworkById(id); }

    public List<Artwork> getArtworksByMuseum(int museumId) {
        return repo.getArtworksByMuseum(museumId);
    }

    public void search(String query) {
        if (query == null || query.trim().isEmpty()) {
            museumsLive.setValue(repo.getAllMuseums());
            artworksLive.setValue(repo.getAllArtworks());
        } else {
            museumsLive.setValue(repo.searchMuseums(query));
            artworksLive.setValue(repo.searchArtworks(query));
        }
    }

    public void toggleMuseumFavorite(int id) {
        repo.toggleMuseumFavorite(id);
        favoriteMuseumsLive.setValue(repo.getFavoriteMuseums());
        museumsLive.setValue(repo.getAllMuseums());
    }

    public void toggleArtworkFavorite(int id) {
        repo.toggleArtworkFavorite(id);
        favoriteArtworksLive.setValue(repo.getFavoriteArtworks());
        artworksLive.setValue(repo.getAllArtworks());

        Artwork daily = dailyArtLive.getValue();
        if (daily != null && daily.getId() == id) {
            dailyArtLive.setValue(repo.getArtworkById(id));
        }
    }
}