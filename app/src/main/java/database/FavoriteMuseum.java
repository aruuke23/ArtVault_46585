package com.example.artvault.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorite_museums")
public class FavoriteMuseum {
    @PrimaryKey
    private int id;
    private String name;
    private String city;
    private String country;
    private String museumImageUrl;
    private int foundedYear;

    public FavoriteMuseum(int id, String name, String city, String country, String museumImageUrl, int foundedYear) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.country = country;
        this.museumImageUrl = museumImageUrl;
        this.foundedYear = foundedYear;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getMuseumImageUrl() { return museumImageUrl; }
    public void setMuseumImageUrl(String museumImageUrl) { this.museumImageUrl = museumImageUrl; }

    public int getFoundedYear() { return foundedYear; }
    public void setFoundedYear(int foundedYear) { this.foundedYear = foundedYear; }
}