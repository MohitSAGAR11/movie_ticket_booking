package service;

import model.Movie;
import model.Show;

import java.util.UUID;

public class AdminService {
    public Movie addMovie(String title, String genre) {
        return new Movie(title, genre, 120, "English", "UA");
    }

    public Show addShow(UUID movieId, UUID screenId, java.time.LocalDateTime time, double price , UUID theatreId) {
        return new Show(movieId, screenId, time, price , theatreId);
    }
}
