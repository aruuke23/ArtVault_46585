package com.example.artvault.model;

public class Museum {

    private int id;
    private String name;
    private String city;
    private String country;
    private String description;
    private int artworksCount;
    private int visitorsYear;
    private int foundedYear;
    private String emoji;
    private boolean isFavorite;

    // --- Getters & Setters ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getArtworksCount() {
        return artworksCount;
    }

    public void setArtworksCount(int artworksCount) {
        this.artworksCount = artworksCount;
    }

    public int getVisitorsYear() {
        return visitorsYear;
    }

    public void setVisitorsYear(int visitorsYear) {
        this.visitorsYear = visitorsYear;
    }

    public int getFoundedYear() {
        return foundedYear;
    }

    public void setFoundedYear(int foundedYear) {
        this.foundedYear = foundedYear;
    }

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
}