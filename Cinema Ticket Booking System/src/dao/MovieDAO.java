package dao;

import model.Movie;
import util.DBConnection;

import java.sql.*;

public class MovieDAO {

    public int insertMovie(Movie movie) throws SQLException {
        String checkSql = "SELECT id FROM movies WHERE title = ? AND language = ?";
        String insertSql = "INSERT INTO movies(title, language, duration_min, certification, status, created_at) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSql)) {

            check.setString(1, movie.getTitle());
            check.setString(2, movie.getLanguage());
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id"); // already exists -> return id
                }
            }

            try (PreparedStatement pst = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, movie.getTitle());
                pst.setString(2, movie.getLanguage());
                pst.setInt(3, movie.getDurationMin());
                pst.setString(4, movie.getCertification());
                pst.setString(5, movie.getStatus());
                pst.setTimestamp(6, Timestamp.valueOf(movie.getCreatedAt()));
                int affected = pst.executeUpdate();
                if (affected == 0) throw new SQLException("Creating movie failed, no rows affected.");
                try (ResultSet keys = pst.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1);
                    else throw new SQLException("Creating movie failed, no ID obtained.");
                }
            }
        }
    }
}
