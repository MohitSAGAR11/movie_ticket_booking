package service;

import enums.PaymentMethod;
import enums.PaymentStatus;
import model.Booking;
import model.Payment;
import model.Refund;
import model.User;
import strategy.IPaymentGateway;

import java.util.UUID;

public class PaymentService {
    private IPaymentGateway gateway;

    public PaymentService(IPaymentGateway gateway) {
        this.gateway = gateway;
    }

    /**
     * Initiates and completes a payment for a booking
     */
    public Payment initiatePayment(Booking booking, User user, PaymentMethod method) {
        // 1. Create Payment record
        Payment payment = new Payment(booking.getId(), user.getId(), booking.getTotalAmount(), method);

        // 2. Call the Strategy Gateway
        boolean success = gateway.pay(booking.getTotalAmount());

        if (success) {
            payment.setSuccess(UUID.randomUUID().toString()); // Mocking gateway transaction ID
            System.out.println("Payment Success: " + payment.getId());
        } else {
            throw new RuntimeException("Payment failed at Gateway.");
        }

        return payment;
    }

    /**
     * Handles the refund logic if a booking is cancelled
     */
    public Refund initiateRefund(Payment payment, Booking booking, String reason) {
        // Business Rule: Standard 10% cancellation fee logic could go here
        double refundAmount = payment.getStatus() == PaymentStatus.SUCCESS ? booking.getTotalAmount() : 0.0;

        Refund refund = new Refund(payment.getId(), booking.getId(), refundAmount, reason);

        boolean gatewayRefundSuccess = gateway.refund(refundAmount);

        if (gatewayRefundSuccess) {
            refund.settle();
            System.out.println("Refund processed for Booking: " + booking.getId());
        }

        return refund;
    }

    public void setGateway(IPaymentGateway gateway) {
        this.gateway = gateway;
    }
}
