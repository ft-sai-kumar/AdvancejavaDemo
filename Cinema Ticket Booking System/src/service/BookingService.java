package service;

import dao.BookingDAO;
import dao.SeatDAO;
import model.Show;

import java.sql.SQLException;
import java.util.List;

public class BookingService {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final SeatDAO seatDAO = new SeatDAO();

    public void viewSeats(int showId) {
        try {
            List<SeatDAO.SeatInfo> seats = seatDAO.getSeatsForShow(showId);
            // Simple console map:
            System.out.println("Seat map for show " + showId + ":");
            seats.forEach(s -> System.out.println(s));
        } catch (SQLException ex) {
            System.err.println("Error fetching seats: " + ex.getMessage());
        }
    }

    public int book(String userName, String userPhone, int showId, List<Integer> seatIds, double total) {
        try {
            return bookingDAO.bookSeats(userName, userPhone, showId, seatIds, total);
        } catch (SQLException ex) {
            System.err.println("Booking failed: " + ex.getMessage());
            return -1;
        }
    }

    public boolean confirmPayment(int bookingId, double amount, String method, String txnRef) {
        try {
            return bookingDAO.confirmPayment(bookingId, amount, method, txnRef);
        } catch (SQLException ex) {
            System.err.println("Payment confirm failed: " + ex.getMessage());
            return false;
        }
    }

    public boolean cancel(int bookingId) {
        try {
            return bookingDAO.cancelBooking(bookingId);
        } catch (SQLException ex) {
            System.err.println("Cancel failed: " + ex.getMessage());
            return false;
        }
    }
}
