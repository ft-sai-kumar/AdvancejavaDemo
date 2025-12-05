package dao;

import util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

public class BookingDAO {

    /**
     * Book multiple show_seat ids atomically. Returns booking id.
     * Steps:
     *  - Begin transaction
     *  - For each show_seat: SELECT ... FOR UPDATE -> ensure status = 'AVAILABLE'
     *  - Update show_seat.status = 'BOOKED'
     *  - Insert booking and booking_items
     *  - Commit
     */
    public int bookSeats(String userName, String userPhone, int showId, List<Integer> showSeatIds, double totalAmount) throws SQLException {
        String selectSeat = "SELECT id, status, price FROM show_seats WHERE id = ? AND show_id = ? FOR UPDATE";
        String updateSeat = "UPDATE show_seats SET status = 'BOOKED' WHERE id = ?";
        String insertBooking = "INSERT INTO bookings(user_name, user_phone, show_id, total_amount, status, booked_at) VALUES (?, ?, ?, ?, ?, ?)";
        String insertItem = "INSERT INTO booking_items(booking_id, show_seat_id, price) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Validate seats and lock them
            for (Integer seatId : showSeatIds) {
                try (PreparedStatement pst = conn.prepareStatement(selectSeat)) {
                    pst.setInt(1, seatId);
                    pst.setInt(2, showId);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Seat not found: " + seatId);
                        String status = rs.getString("status");
                        if (!"AVAILABLE".equalsIgnoreCase(status)) throw new SQLException("Seat not available: " + seatId);
                    }
                }
            }

            // mark seats as BOOKED
            try (PreparedStatement pstUpd = conn.prepareStatement(updateSeat)) {
                for (Integer seatId : showSeatIds) {
                    pstUpd.setInt(1, seatId);
                    pstUpd.addBatch();
                }
                pstUpd.executeBatch();
            }

            // create booking
            int bookingId;
            try (PreparedStatement pstBook = conn.prepareStatement(insertBooking, Statement.RETURN_GENERATED_KEYS)) {
                pstBook.setString(1, userName);
                pstBook.setString(2, userPhone);
                pstBook.setInt(3, showId);
                pstBook.setDouble(4, totalAmount);
                pstBook.setString(5, "PENDING_PAYMENT");
                pstBook.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
                pstBook.executeUpdate();
                try (ResultSet keys = pstBook.getGeneratedKeys()) {
                    if (keys.next()) bookingId = keys.getInt(1);
                    else throw new SQLException("Creating booking failed, no ID.");
                }
            }

            try (PreparedStatement pstItem = conn.prepareStatement(insertItem)) {
                for (Integer seatId : showSeatIds) {
                    // price: select from show_seats (we locked earlier but didn't fetch price for all; fetch it quickly)
                    double price;
                    try (PreparedStatement pstPrice = conn.prepareStatement("SELECT price FROM show_seats WHERE id = ?")) {
                        pstPrice.setInt(1, seatId);
                        try (ResultSet rs = pstPrice.executeQuery()) {
                            rs.next();
                            price = rs.getDouble(1);
                        }
                    }
                    pstItem.setInt(1, bookingId);
                    pstItem.setInt(2, seatId);
                    pstItem.setDouble(3, price);
                    pstItem.addBatch();
                }
                pstItem.executeBatch();
            }

            conn.commit();
            return bookingId;
        } catch (SQLException ex) {
            if (conn != null) try { conn.rollback(); } catch (SQLException e) { /* ignore */ }
            throw ex;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignore) {}
            }
        }
    }

    public boolean confirmPayment(int bookingId, double amount, String method, String txnRef) throws SQLException {
        String insertPayment = "INSERT INTO payments(booking_id, amount, method, status, txn_ref, paid_at) VALUES (?, ?, ?, ?, ?, ?)";
        String updateBooking = "UPDATE bookings SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstPay = conn.prepareStatement(insertPayment)) {
                pstPay.setInt(1, bookingId);
                pstPay.setDouble(2, amount);
                pstPay.setString(3, method);
                pstPay.setString(4, "SUCCESS");
                pstPay.setString(5, txnRef);
                pstPay.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
                pstPay.executeUpdate();
            }
            try (PreparedStatement pstUpd = conn.prepareStatement(updateBooking)) {
                pstUpd.setString(1, "CONFIRMED");
                pstUpd.setInt(2, bookingId);
                pstUpd.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException ex) {
            throw ex;
        }
    }

    public boolean cancelBooking(int bookingId) throws SQLException {
        // This simple implementation: set booking CANCELLED, free seats, and mark refund pending
        String findItems = "SELECT show_seat_id FROM booking_items WHERE booking_id = ?";
        String freeSeat = "UPDATE show_seats SET status = 'AVAILABLE' WHERE id = ?";
        String updateBooking = "UPDATE bookings SET status = ?, total_amount = 0 WHERE id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstFind = conn.prepareStatement(findItems)) {
                pstFind.setInt(1, bookingId);
                try (ResultSet rs = pstFind.executeQuery()) {
                    try (PreparedStatement pstFree = conn.prepareStatement(freeSeat)) {
                        while (rs.next()) {
                            pstFree.setInt(1, rs.getInt("show_seat_id"));
                            pstFree.addBatch();
                        }
                        pstFree.executeBatch();
                    }
                }
            }
            try (PreparedStatement pstUpd = conn.prepareStatement(updateBooking)) {
                pstUpd.setString(1, "CANCELLED");
                pstUpd.setInt(2, bookingId);
                pstUpd.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException ex) {
            throw ex;
        }
    }
}
