package model;

import java.util.UUID;

public class Movie {
    private UUID id;
    private String title;
    private String genre;
    private int durationMins;
    private String language;
    private String rating;

    public Movie(String title, String genre, int durationMins, String language, String rating) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.genre = genre;
        this.durationMins = durationMins;
        this.language = language;
        this.rating = rating;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }
}