package dao;

import util.DBConnection;

import java.sql.*;

public class PaymentDAO {
    public void makePayment(int bookingId, double amount, String method, String txnRef) throws SQLException {
        String insert = "INSERT INTO payments(booking_id, amount, method, status, txn_ref) VALUES (?, ?, ?, 'SUCCESS', ?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                ps.setInt(1, bookingId);
                ps.setDouble(2, amount);
                ps.setString(3, method);
                ps.setString(4, txnRef);
                ps.executeUpdate();
            }
            // update booking status
            try (PreparedStatement ps2 = con.prepareStatement("UPDATE bookings SET status = 'CONFIRMED' WHERE id = ?")) {
                ps2.setInt(1, bookingId);
                ps2.executeUpdate();
            }
            con.commit();
        } catch (Exception e) {
            throw new SQLException("Payment failed", e);
        }
    }
}
