package dao;

import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeatDAO {

    public static class SeatInfo {
        public int id;
        public String rowLabel;
        public int seatNo;
        public String status;
        public double price;
        public SeatInfo(int id, String rowLabel, int seatNo, String status, double price) {
            this.id = id; this.rowLabel = rowLabel; this.seatNo = seatNo; this.status = status; this.price = price;
        }
        @Override public String toString() {
            return rowLabel + seatNo + "(" + status + ", id=" + id + ", price=" + price + ")";
        }
    }

    public List<SeatInfo> getSeatsForShow(int showId) throws SQLException {
        String sql = "SELECT ss.id, s.row_label, s.seat_no, ss.status, ss.price FROM show_seats ss JOIN seats s ON ss.seat_id = s.id WHERE ss.show_id = ? ORDER BY s.row_label, s.seat_no";
        List<SeatInfo> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, showId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    list.add(new SeatInfo(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4), rs.getDouble(5)));
                }
            }
        }
        return list;
    }
}
