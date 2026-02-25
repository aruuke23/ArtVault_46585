package com.example.artvault.model;

public class FactItem {
    private int id;
    private String emoji;
    private String tag;
    private String title;
    private String fact;
    private String imageUrl;

    public FactItem(int id, String emoji, String tag, String title, String fact, String imageUrl) {
        this.id = id;
        this.emoji = emoji;
        this.tag = tag;
        this.title = title;
        this.fact = fact;
        this.imageUrl = imageUrl;
    }

    public int getId()         { return id; }
    public String getEmoji()   { return emoji; }
    public String getTag()     { return tag; }
    public String getTitle()   { return title; }
    public String getFact()    { return fact; }
    public String getImageUrl(){ return imageUrl; }
}