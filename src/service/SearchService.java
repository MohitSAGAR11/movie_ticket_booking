package service;

import model.Movie;
import model.Show;
import model.Theatre;
import repository.ShowRepository;
import repository.TheatreRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class SearchService {
    private final TheatreRepository theatreRepo;
    private final ShowRepository showRepo;

    public SearchService(TheatreRepository theatreRepo, ShowRepository showRepo) {
        this.theatreRepo = theatreRepo;
        this.showRepo = showRepo;
    }

    // Path A: City -> Theatre List -> Show List
    public List<Theatre> getTheatresInCity(UUID cityId) {
        return theatreRepo.findByCity(cityId);
    }

    public List<Show> getShowsAtTheatre(UUID theatreId) {
        return showRepo.findByTheatre(theatreId);
    }

    // Path B: City -> Show List -> Theatre List
    public List<Show> getShowsByCity(UUID cityId) {
        // Logic: Get all theatres in a city, then all shows in those theatres
        List<Theatre> cityTheatres = theatreRepo.findByCity(cityId);
        List<Show> cityShows = new ArrayList<>();
        for (Theatre t : cityTheatres) {
            cityShows.addAll(showRepo.findByTheatre(t.getId()));
        }
        return cityShows;
    }
}
