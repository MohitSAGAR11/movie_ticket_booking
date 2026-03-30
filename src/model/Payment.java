package model;

import enums.PaymentMethod;
import enums.PaymentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class Payment {
    private final UUID id;
    private UUID bookingId;
    private UUID userId;
    private double amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private String gatewayTxnId;
    private LocalDateTime initiatedAt;

    public Payment(UUID bookingId, UUID userId, double amount, PaymentMethod method) {
        this.id = UUID.randomUUID();
        this.bookingId = bookingId;
        this.userId = userId;
        this.amount = amount;
        this.method = method;
        this.status = PaymentStatus.PENDING;
        this.initiatedAt = LocalDateTime.now();
    }

    public void setSuccess(String txnId) {
        this.status = PaymentStatus.SUCCESS;
        this.gatewayTxnId = txnId;
    }

    public UUID getId() {
        return id;
    }

    public PaymentStatus getStatus() {
        return status;
    }
}