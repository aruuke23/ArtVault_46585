package com.example.artvault.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorite_artists")
public class FavoriteArtist {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String nationality;
    private String birthYear;
    private String deathYear;
    private String portraitUrl;
    private String description;

    public FavoriteArtist(String name, String nationality, String birthYear, String deathYear, String portraitUrl, String description) {
        this.name = name;
        this.nationality = nationality;
        this.birthYear = birthYear;
        this.deathYear = deathYear;
        this.portraitUrl = portraitUrl;
        this.description = description;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getBirthYear() { return birthYear; }
    public void setBirthYear(String birthYear) { this.birthYear = birthYear; }

    public String getDeathYear() { return deathYear; }
    public void setDeathYear(String deathYear) { this.deathYear = deathYear; }

    public String getPortraitUrl() { return portraitUrl; }
    public void setPortraitUrl(String portraitUrl) { this.portraitUrl = portraitUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}