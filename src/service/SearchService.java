package service;

import model.Movie;
import model.Theatre;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SearchService {
    private List<Theatre> theatres = new ArrayList<>();

    public List<Theatre> showTheatres(UUID cityId) {
        return theatres.stream().filter(t -> t.getCityId().equals(cityId)).toList();
    }

    public List<Movie> showMovies(UUID cityId) {
        // Implementation logic to traverse Theatre -> Screen -> Show -> Movie
        return new ArrayList<>();
    }
}
