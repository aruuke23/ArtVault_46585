package com.example.artvault.model;

public class Artwork {
    private int id;
    private String title;
    private String artist;
    private int year;
    private String technique;
    private String dimensions;
    private String style;
    private String description;
    private String emoji;
    private int museumId;
    private boolean isDailyArt;
    private boolean isFavorite;
    private String imageUrl;  // СВОЕ изображение для картины дня

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }

    public String getArtist() { return artist; }
    public void setArtist(String a) { this.artist = a; }

    public int getYear() { return year; }
    public void setYear(int y) { this.year = y; }

    public String getTechnique() { return technique; }
    public void setTechnique(String t) { this.technique = t; }

    public String getDimensions() { return dimensions; }
    public void setDimensions(String d) { this.dimensions = d; }

    public String getStyle() { return style; }
    public void setStyle(String s) { this.style = s; }

    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }

    public String getEmoji() { return emoji; }
    public void setEmoji(String e) { this.emoji = e; }

    public int getMuseumId() { return museumId; }
    public void setMuseumId(int m) { this.museumId = m; }

    public boolean isDailyArt() { return isDailyArt; }
    public void setDailyArt(boolean d) { this.isDailyArt = d; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean f) { this.isFavorite = f; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}