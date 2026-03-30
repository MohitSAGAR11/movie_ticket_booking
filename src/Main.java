import enums.*;
import model.*;
import repository.*;
import service.BookingService;
import service.PaymentService;
import strategy.UPIGateway;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // 1. Initialize Repositories and Services
        MovieRepository movieRepo = new MovieRepository();
        TheatreRepository theatreRepo = new TheatreRepository();
        ShowRepository showRepo = new ShowRepository();
        BookingRepository bookingRepo = new BookingRepository();

        BookingService bookingService = new BookingService(bookingRepo);
        PaymentService paymentService = new PaymentService(new UPIGateway());

        // 2. Pre-fill Mock Data
        seedData(movieRepo, theatreRepo, showRepo);

        System.out.println("=== WELCOME TO THE BOOKING SYSTEM ===");

        // STEP: User Identification
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        User user = new User(name, name.toLowerCase() + "@mail.com");

        // STEP: Select City
        List<String> cities = List.of("Bengaluru", "Mumbai", "Delhi");
        System.out.println("\nSelect City:");
        for (int i = 0; i < cities.size(); i++) System.out.println((i + 1) + ". " + cities.get(i));
        int cityIdx = Integer.parseInt(scanner.nextLine()) - 1;
        String selectedCity = cities.get(cityIdx);

        // STEP: Choose View Type
        System.out.println("\nHow would you like to browse in " + selectedCity + "?");
        System.out.println("1. View All Shows\n2. View All Theatres");
        String choice = scanner.nextLine();

        if (choice.equals("2")) {
            System.out.println("\nTheatres in " + selectedCity + ":");
            theatreRepo.findAll()
                    // If you don't have a City Repo yet, this is a quick fix:
                    .forEach(t -> System.out.println("- " + t.getName()));
            System.out.println("(Continuing to show selection...)");
        }

        // STEP: Select Show
        List<Show> availableShows = showRepo.findAll(); // Usually filtered by city/theatre
        System.out.println("\nAvailable Shows:");
        for (int i = 0; i < availableShows.size(); i++) {
            Show s = availableShows.get(i);
            Movie m = movieRepo.findById(s.getMovieId()).orElse(null);
            // Use the new formatted string method here
            System.out.println((i + 1) + ". " + (m != null ? m.getTitle() : "Movie") + " @ " + s.getFormattedStartTime());
        }
        System.out.print("Select Show Number: ");
        Show selectedShow = availableShows.get(Integer.parseInt(scanner.nextLine()) - 1);

        // STEP: Select Seats
        System.out.println("\n--- SEAT MAP ---");
        selectedShow.getSeats().values().forEach(s ->
                System.out.println("ID: " + s.getId() + " | " + s.getRow() + s.getNumber() + " [" + s.getType() + "] - " + s.getStatus()));

        System.out.print("\nEnter Seat UUID to Book: ");
        UUID seatId = UUID.fromString(scanner.nextLine());

        try {
            // STEP: Booking & Payment logic
            Booking myBooking = bookingService.bookTickets(selectedShow, List.of(seatId), user.getId());
            System.out.println("\nTotal Price: ₹" + myBooking.getTotalAmount());

            System.out.print("Confirm Payment? (Y/N): ");
            if (scanner.nextLine().equalsIgnoreCase("Y")) {
                Payment txn = paymentService.initiatePayment(myBooking, user, PaymentMethod.UPI);

                if (txn.getStatus() == PaymentStatus.SUCCESS) {
                    myBooking.confirm();
                    selectedShow.getSeats().get(seatId).book();
                    System.out.println("\n✅ BOOKING SUCCESSFUL! Booking ID: " + myBooking.getId());
                }
            } else {
                System.out.println("Payment Aborted.");
            }
        } catch (Exception e) {
            System.err.println("Transaction Failed: " + e.getMessage());
        }
    }

    private static void seedData(MovieRepository mr, TheatreRepository tr, ShowRepository sr) {
        // 1. Create a Movie
        Movie m1 = new Movie("Inception", "Sci-Fi", 148, "English", "UA");
        mr.save(m1);

        // 2. Setup Location Data (Since Theatre needs a cityId)
        UUID bengaluruId = UUID.randomUUID();
        UUID screenId = UUID.randomUUID();

        // 3. Create a Theatre
        Theatre t1 = new Theatre("PVR Forum", "Koramangala, Bengaluru", bengaluruId);
        tr.save(t1);

        // 4. Create a Show
        // Constructor order: (movieId, screenId, startTime, basePrice, theatreId)
        Show s1 = new Show(
                m1.getId(),
                screenId,
                java.time.LocalDateTime.now().plusHours(3),
                350.0,
                t1.getId()
        );

        // 5. Add Seats to the Show
        Seat seat1 = new Seat("A", 1, enums.SeatType.VIP);
        Seat seat2 = new Seat("A", 2, enums.SeatType.VIP);
        Seat seat3 = new Seat("H", 10, enums.SeatType.RECLINER);

        s1.getSeats().put(seat1.getId(), seat1);
        s1.getSeats().put(seat2.getId(), seat2);
        s1.getSeats().put(seat3.getId(), seat3);

        // 6. Save the Show
        sr.save(s1);

        System.out.println("System Seeded: 1 Movie, 1 Theatre, 1 Show with 3 Seats.");
    }
}