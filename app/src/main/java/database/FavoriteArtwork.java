package com.example.artvault.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorite_artworks")
public class FavoriteArtwork {
    @PrimaryKey
    private int id;
    private String title;
    private String artist;
    private int year;
    private String imageUrl;
    private int museumId;

    public FavoriteArtwork(int id, String title, String artist, int year, String imageUrl, int museumId) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.year = year;
        this.imageUrl = imageUrl;
        this.museumId = museumId;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getMuseumId() { return museumId; }
    public void setMuseumId(int museumId) { this.museumId = museumId; }
}