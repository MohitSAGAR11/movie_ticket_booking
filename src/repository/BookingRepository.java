package repository;

import model.Booking;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BookingRepository {
    private final Map<UUID, Booking> storage = new ConcurrentHashMap<>();

    public Booking save(Booking booking) {
        if (booking.getId() == null) {
            return booking;
        }
        storage.put(booking.getId(), booking);
        return booking;
    }

    public Optional<Booking> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Booking> findByUserId(UUID userId) {
        return storage.values().stream()
                .filter(b -> b.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public void delete(UUID id) {
        storage.remove(id);
    }
}
