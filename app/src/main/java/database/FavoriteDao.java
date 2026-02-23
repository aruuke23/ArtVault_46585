package com.example.artvault.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface FavoriteDao {

    // Artworks
    @Insert
    void insertArtwork(FavoriteArtwork artwork);

    @Delete
    void deleteArtwork(FavoriteArtwork artwork);

    @Query("SELECT * FROM favorite_artworks")
    List<FavoriteArtwork> getAllFavoriteArtworks();

    @Query("SELECT * FROM favorite_artworks WHERE id = :id")
    FavoriteArtwork getFavoriteArtworkById(int id);

    @Query("DELETE FROM favorite_artworks WHERE id = :id")
    void deleteArtworkById(int id);

    // Museums
    @Insert
    void insertMuseum(FavoriteMuseum museum);

    @Delete
    void deleteMuseum(FavoriteMuseum museum);

    @Query("SELECT * FROM favorite_museums")
    List<FavoriteMuseum> getAllFavoriteMuseums();

    @Query("SELECT * FROM favorite_museums WHERE id = :id")
    FavoriteMuseum getFavoriteMuseumById(int id);

    @Query("DELETE FROM favorite_museums WHERE id = :id")
    void deleteMuseumById(int id);

    // Artists
    @Insert
    void insertArtist(FavoriteArtist artist);

    @Delete
    void deleteArtist(FavoriteArtist artist);

    @Query("SELECT * FROM favorite_artists")
    List<FavoriteArtist> getAllFavoriteArtists();

    @Query("SELECT * FROM favorite_artists WHERE id = :id")
    FavoriteArtist getFavoriteArtistById(int id);

    @Query("DELETE FROM favorite_artists WHERE id = :id")
    void deleteArtistById(int id);
}