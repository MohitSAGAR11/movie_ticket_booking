package model;

import enums.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Booking {
    private UUID id;
    private UUID userId;
    private UUID showId;
    private List<UUID> seatIds;
    private double totalAmount;
    private BookingStatus status;
    private LocalDateTime createdAt;

    public Booking(UUID userId, UUID showId, List<UUID> seatIds, double totalAmount) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.showId = showId;
        this.seatIds = seatIds;
        this.totalAmount = totalAmount;
        this.status = BookingStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void confirm() {
        this.status = BookingStatus.CONFIRMED;
    }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }

    public UUID getId() {
        return id;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public List<UUID> getSeatIds() {
        return seatIds;
    }

    public Object getUserId() {
        return userId;
    }

    public void setStatus(BookingStatus bookingStatus) {
        this.status = bookingStatus;
    }
}
