package model;

import enums.RefundStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class Refund {
    private UUID id;
    private UUID paymentId;
    private UUID bookingId;
    private double amount;
    private String reason;
    private RefundStatus status;
    private LocalDateTime initiatedAt;
    private LocalDateTime settledAt;

    public Refund(UUID paymentId, UUID bookingId, double amount, String reason) {
        this.id = UUID.randomUUID();
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.reason = reason;
        this.status = RefundStatus.INITIATED;
        this.initiatedAt = LocalDateTime.now();
    }

    public void settle() {
        this.status = RefundStatus.PROCESSED;
        this.settledAt = LocalDateTime.now();
    }
}
