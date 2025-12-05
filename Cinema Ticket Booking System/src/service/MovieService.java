package service;

import dao.MovieDAO;
import model.Movie;

public class MovieService {
    private final MovieDAO dao = new MovieDAO();

    public int addMovie(String title, String language, int duration, String certification) {
        try {
            Movie m = new Movie(title, language, duration, certification);
            return dao.insertMovie(m);
        } catch (Exception ex) {
            System.err.println("Failed to add movie: " + ex.getMessage());
            return -1;
        }
    }
}
