package model;

import enums.ShowStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Show {
    private final UUID id;
    private final UUID movieId;
    private final UUID theatreId;
    private final UUID screenId;
    private LocalDateTime startTime;
    private final double basePrice;
    private ShowStatus status = ShowStatus.ACTIVE;
    private final Map<UUID, Seat> seats = new HashMap<>();

    public Show(UUID movieId, UUID screenId, LocalDateTime startTime, double basePrice, UUID theatreId) {
        this.id = UUID.randomUUID();
        this.movieId = movieId;
        this.screenId = screenId;
        this.startTime = startTime;
        this.basePrice = basePrice;
        this.theatreId = theatreId;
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

    public UUID getTheatreId() {
        return theatreId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public int getStartTime() {
        return Integer.parseInt(startTime.toString());
    }

    // Inside Show.java
    public String getFormattedStartTime() {
        // Returns a human-readable format like "18:10" or "2026-03-30 18:10"
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return startTime.format(formatter);
    }
}
