package service;

import model.Booking;
import model.Seat;
import model.Show;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingService {
    private PricingEngine pricingEngine = new PricingEngine();

    public Booking bookTickets(Show show, List<UUID> seatIds, UUID userId) {
        List<Seat> selectedSeats = new ArrayList<>();
        double total = 0;

        for (UUID sid : seatIds) {
            Seat seat = show.getSeats().get(sid);
            if (seat == null || !seat.lock(userId)) {
                throw new RuntimeException("Seat unavailable: " + sid);
            }
            selectedSeats.add(seat);
            total += pricingEngine.calcPrice(show, seat.getType());
        }

        return new Booking(userId, show.getId(), seatIds, total);
    }
}
