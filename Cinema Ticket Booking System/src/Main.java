import service.BookingService;
import service.MovieService;
import dao.SeatDAO;

import java.util.*;
import java.util.stream.Collectors;

public class Main {
    private static final Scanner SC = new Scanner(System.in);
    private static final MovieService movieService = new MovieService();
    private static final BookingService bookingService = new BookingService();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nSelect User Type\n1 Admin\n2 Customer\n3 Exit");
            int user = Integer.parseInt(SC.nextLine());
            if (user == 1) adminMenu();
            else if (user == 2) customerMenu();
            else break;
        }
    }

    private static void adminMenu() {
        while (true) {
            System.out.println("\nAdmin Menu: 1 Add Movie 2 Create Show 3 Back");
            int c = Integer.parseInt(SC.nextLine());
            if (c == 1) addMovieFlow();
            else if (c == 2) createShowFlow();
            else break;
        }
    }

    private static void addMovieFlow() {
        System.out.print("Title: "); String title = SC.nextLine();
        System.out.print("Language: "); String lang = SC.nextLine();
        System.out.print("Duration (min): "); int dur = Integer.parseInt(SC.nextLine());
        System.out.print("Certification: "); String cert = SC.nextLine();
        int id = movieService.addMovie(title, lang, dur, cert);
        System.out.println(id > 0 ? "Movie added with id " + id : "Failed to add movie");
    }

    private static void createShowFlow() {
        try {
            System.out.print("Movie ID: "); int movieId = Integer.parseInt(SC.nextLine());
            System.out.print("Auditorium ID: "); int audId = Integer.parseInt(SC.nextLine());
            System.out.print("Show start (yyyy-MM-ddTHH:mm): "); String start = SC.nextLine();
            System.out.print("Show end (yyyy-MM-ddTHH:mm): "); String end = SC.nextLine();
            java.time.LocalDateTime s = java.time.LocalDateTime.parse(start);
            java.time.LocalDateTime e = java.time.LocalDateTime.parse(end);

            dao.ShowDAO showDAO = new dao.ShowDAO();
            if (showDAO.isConflict(audId, s, e)) {
                System.out.println("Scheduling conflict detected.");
            } else {
                model.Show show = new model.Show(movieId, audId, s, e);
                int id = showDAO.createShow(show);
                System.out.println("Show created with id " + id);
            }
        } catch (Exception ex) {
            System.err.println("Error creating show: " + ex.getMessage());
        }
    }

    private static void customerMenu() {
        while (true) {
            System.out.println("\nCustomer Menu: 1 View Seats 2 Book Tickets 3 Confirm Payment 4 Cancel Booking 5 Back");
            int c = Integer.parseInt(SC.nextLine());
            if (c == 1) viewSeatsFlow();
            else if (c == 2) bookTicketsFlow();
            else if (c == 3) confirmPaymentFlow();
            else if (c == 4) cancelBookingFlow();
            else break;
        }
    }

    private static void viewSeatsFlow() {
        System.out.print("Show ID: "); int showId = Integer.parseInt(SC.nextLine());
        bookingService.viewSeats(showId);
    }

    private static void bookTicketsFlow() {
        try {
            System.out.print("Your name: "); String name = SC.nextLine();
            System.out.print("Phone: "); String phone = SC.nextLine();
            System.out.print("Show ID: "); int showId = Integer.parseInt(SC.nextLine());
            bookingService.viewSeats(showId);
            System.out.print("Enter comma-separated show_seat_ids to book: ");
            String ids = SC.nextLine();
            List<Integer> seatIds = Arrays.stream(ids.split(",")).map(String::trim).map(Integer::parseInt).collect(Collectors.toList());
            System.out.print("Total amount: "); double total = Double.parseDouble(SC.nextLine());
            int bookingId = bookingService.book(name, phone, showId, seatIds, total);
            System.out.println(bookingId > 0 ? "Booked! Booking id: " + bookingId : "Booking failed");
        } catch (Exception ex) {
            System.err.println("Booking error: " + ex.getMessage());
        }
    }

    private static void confirmPaymentFlow() {
        System.out.print("Booking ID: "); int bid = Integer.parseInt(SC.nextLine());
        System.out.print("Amount: "); double amount = Double.parseDouble(SC.nextLine());
        System.out.print("Method (Cash/Card/UPI): "); String method = SC.nextLine();
        System.out.print("Txn ref: "); String txn = SC.nextLine();
        boolean ok = bookingService.confirmPayment(bid, amount, method, txn);
        System.out.println(ok ? "Payment confirmed" : "Payment failed");
    }

    private static void cancelBookingFlow() {
        System.out.print("Booking ID: "); int bid = Integer.parseInt(SC.nextLine());
        boolean ok = bookingService.cancel(bid);
        System.out.println(ok ? "Cancelled" : "Cancel failed");
    }
}
