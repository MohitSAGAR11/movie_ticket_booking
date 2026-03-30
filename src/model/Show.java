package model;

import enums.ShowStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Show {
    private final UUID id;
    private final UUID movieId;
    private UUID screenId;
    private LocalDateTime startTime;
    private final double basePrice;
    private ShowStatus status = ShowStatus.ACTIVE;
    private final Map<UUID, Seat> seats = new HashMap<>();

    public Show(UUID movieId, UUID screenId, LocalDateTime startTime, double basePrice) {
        this.id = UUID.randomUUID();
        this.movieId = movieId;
        this.screenId = screenId;
        this.startTime = startTime;
        this.basePrice = basePrice;
    }

    public UUID getId() {
        return id;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public float getDemandFactor() {
        return 1.0f;
    }

    public Map<UUID, Seat> getSeats() {
        return seats;
    }

    public UUID getMovieId() {
        return movieId;
    }

    public ShowStatus getStatus() {
        return status;
    }

    public void setStatus(ShowStatus status) {
        this.status = status;
    }
}
