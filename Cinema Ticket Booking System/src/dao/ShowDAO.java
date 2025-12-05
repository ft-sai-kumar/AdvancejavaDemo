package dao;

import model.Show;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;

public class ShowDAO {

    public boolean isConflict(int auditoriumId, LocalDateTime start, LocalDateTime end) throws SQLException {
        String sql = "SELECT id FROM shows WHERE auditorium_id = ? AND NOT (end_time <= ? OR show_time >= ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, auditoriumId);
            pst.setTimestamp(2, Timestamp.valueOf(start)); // existing end <= new start -> OK
            pst.setTimestamp(3, Timestamp.valueOf(end));   // existing start >= new end -> OK
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int createShow(Show show) throws SQLException {
        String sql = "INSERT INTO shows(movie_id, auditorium_id, show_time, end_time, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, show.getMovieId());
            pst.setInt(2, show.getAuditoriumId());
            pst.setTimestamp(3, Timestamp.valueOf(show.getShowTime()));
            pst.setTimestamp(4, Timestamp.valueOf(show.getEndTime()));
            pst.setString(5, show.getStatus());
            pst.executeUpdate();
            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
                else throw new SQLException("Show insert failed, no id.");
            }
        }
    }
}
