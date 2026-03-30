package repository;

import model.Movie;

import java.util.*;

public class MovieRepository {
    private final Map<UUID, Movie> movies = new HashMap<>();

    public void save(Movie movie) {
        movies.put(movie.getId(), movie);
    }

    public Optional<Movie> findById(UUID id) {
        return Optional.ofNullable(movies.get(id));
    }

    public List<Movie> findAll() {
        return new ArrayList<>(movies.values());
    }

    public List<Movie> findByGenre(String genre) {
        return movies.values().stream()
                .filter(m -> m.getGenre().equalsIgnoreCase(genre))
                .toList();
    }
}