package model;

import enums.SeatStatus;
import enums.SeatType;

import java.time.LocalDateTime;
import java.util.UUID;

public class Seat {
    private final UUID id;
    private String row;
    private int number;
    private SeatType type;
    private SeatStatus status;
    private LocalDateTime lockedUntil;
    private UUID lockedByUserId;

    public Seat(String row, int number, SeatType type) {
        this.id = UUID.randomUUID();
        this.row = row;
        this.number = number;
        this.type = type;
        this.status = SeatStatus.AVAILABLE;
    }

    // Atomic Lock for Concurrency
    public synchronized boolean lock(UUID userId) {
        if (this.status == SeatStatus.AVAILABLE ||
                (this.status == SeatStatus.LOCKED && LocalDateTime.now().isAfter(lockedUntil))) {
            this.status = SeatStatus.LOCKED;
            this.lockedByUserId = userId;
            this.lockedUntil = LocalDateTime.now().plusMinutes(10);
            return true;
        }
        return false;
    }

    public void release() {
        this.status = SeatStatus.AVAILABLE;
        this.lockedByUserId = null;
        this.lockedUntil = null;
    }

    public void book() {
        this.status = SeatStatus.BOOKED;
    }

    public UUID getId() {
        return id;
    }

    public SeatType getType() {
        return type;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public String getRow() {
        return row;
    }

    public String getNumber() {
        return Integer.toString(number);
    }
}
