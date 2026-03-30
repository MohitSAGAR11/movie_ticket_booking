import enums.PaymentMethod;
import enums.PaymentStatus;
import enums.SeatType;
import model.*;
import service.BookingService;
import service.PaymentService;
import strategy.UPIGateway;

import java.util.List;
import java.util.UUID;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        // 1. Init Core Services
        BookingService bookingService = new BookingService();
        // Start with UPI Gateway
        PaymentService paymentService = new PaymentService(new UPIGateway());

        // 2. Setup Mock Show & User
        User user = new User("Mohit", "mohit@dev.com");
        Show show = new Show(UUID.randomUUID(), UUID.randomUUID(), java.time.LocalDateTime.now(), 300.0);
        Seat s1 = new Seat("B", 5, SeatType.RECLINER);
        show.getSeats().put(s1.getId(), s1);

        try {
            // STEP: Customer selects and locks seats
            Booking myBooking = bookingService.bookTickets(show, List.of(s1.getId()), user.getId());

            // STEP: Process Payment
            Payment txn = paymentService.initiatePayment(myBooking, user, PaymentMethod.UPI);

            if (txn.getStatus() == PaymentStatus.SUCCESS) {
                myBooking.confirm();
                s1.book();

                // STEP: Generate Ticket
                Ticket ticket = new Ticket(myBooking.getId(), s1.getId(), myBooking.getTotalAmount());
                System.out.println("Ticket Issued! Seat: B5, Price: ₹" + myBooking.getTotalAmount());
            }

            // OPTIONAL: Cancellation & Refund Scenario
            System.out.println("\n--- Simulating Cancellation ---");
            myBooking.cancel();
            s1.release();
            paymentService.initiateRefund(txn, myBooking, "User requested cancellation");

        } catch (Exception e) {
            System.err.println("Workflow Error: " + e.getMessage());
        }
    }
}