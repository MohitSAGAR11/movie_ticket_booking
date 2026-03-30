package repository;

import model.Show;

import java.util.*;
import java.util.stream.Collectors;

public class ShowRepository {
    private final Map<UUID, Show> shows = new HashMap<>();

    public void save(Show show) {
        shows.put(show.getId(), show);
    }

    public Optional<Show> findById(UUID id) {
        return Optional.ofNullable(shows.get(id));
    }

    // Index-like lookup for performance
    public List<Show> findByTheatre(UUID theatreId) {
        return shows.values().stream()
                .filter(s -> s.getTheatreId().equals(theatreId))
                .collect(Collectors.toList());
    }

    // Find all shows for a specific movie in a list of theatres
    public List<Show> findByMovieAndTheatres(UUID movieId, List<UUID> theatreIds) {
        return shows.values().stream()
                .filter(s -> s.getMovieId().equals(movieId))
                .filter(s -> theatreIds.contains(s.getTheatreId()))
                .collect(Collectors.toList());
    }

    public List<Show> findAll() {
        return new ArrayList<>(shows.values());
    }

}
