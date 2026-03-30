package repository;

import model.Theatre;

import java.util.*;
import java.util.stream.Collectors;

public class TheatreRepository {
    private final Map<UUID, Theatre> theatres = new HashMap<>();

    public void save(Theatre theatre) {
        theatres.put(theatre.getId(), theatre);
    }

    public List<Theatre> findByCity(UUID cityId) {
        return theatres.values().stream()
                .filter(t -> t.getCityId().equals(cityId))
                .collect(Collectors.toList());
    }

    public Optional<Theatre> findById(UUID id) {
        return Optional.ofNullable(theatres.get(id));
    }

    public List<Theatre> findAll() {
        return new ArrayList<>(theatres.values());
    }
}
