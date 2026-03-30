package model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Ticket {
    private UUID id;
    private UUID bookingId;
    private UUID seatId;
    private String qrCode;
    private boolean isUsed;
    private LocalDateTime issuedAt;
    private double price;

    public Ticket(UUID bookingId, UUID seatId, double price) {
        this.id = UUID.randomUUID();
        this.bookingId = bookingId;
        this.seatId = seatId;
        this.qrCode = "QR_" + id.toString();
        this.isUsed = false;
        this.issuedAt = LocalDateTime.now();
        this.price = price;
    }

    public void markUsed() { this.isUsed = true; }
}
