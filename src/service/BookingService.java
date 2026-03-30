package service;

import enums.BookingStatus;
import model.Booking;
import model.Seat;
import model.Show;
import repository.BookingRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingService {
    private final PricingEngine pricingEngine = new PricingEngine();
    private final BookingRepository bookingRepo;

    public BookingService(BookingRepository bookingRepo) {
        this.bookingRepo = bookingRepo;
    }

    public Booking bookTickets(Show show, List<UUID> seatIds, UUID userId) {
        List<Seat> lockedSeats = new ArrayList<>();
        double total = 0;

        try {
            for (UUID sid : seatIds) {
                Seat seat = show.getSeats().get(sid);

                // Try to lock the seat
                if (seat == null || !seat.lock(userId)) {
                    throw new RuntimeException("Seat unavailable: " + sid);
                }

                lockedSeats.add(seat);
                total += pricingEngine.calcPrice(show, seat.getType());
            }

            // 2. Create and Persist the Booking
            Booking booking = new Booking(userId, show.getId(), seatIds, total);
            booking.setStatus(BookingStatus.PENDING); // Assuming it starts as PENDING

            return bookingRepo.save(booking);

        } catch (Exception e) {
            // 3. ROLLBACK: Release any seats we successfully locked before the failure
            for (Seat seat : lockedSeats) {
                seat.release();
            }
            throw new RuntimeException("Booking failed: " + e.getMessage());
        }
    }
}