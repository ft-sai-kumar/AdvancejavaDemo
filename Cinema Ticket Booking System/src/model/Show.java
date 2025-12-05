package model;

import java.time.LocalDateTime;

public class Show {
    private int id;
    private int movieId;
    private int auditoriumId;
    private LocalDateTime showTime;
    private LocalDateTime endTime;
    private String status;

    // constructors, getters, setters
    public Show() {}
    public Show(int movieId, int auditoriumId, LocalDateTime showTime, LocalDateTime endTime) {
        this.movieId = movieId; this.auditoriumId = auditoriumId; this.showTime = showTime; this.endTime = endTime;
        this.status = "SCHEDULED";
    }

    // getters/setters...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }
    public int getAuditoriumId() { return auditoriumId; }
    public void setAuditoriumId(int auditoriumId) { this.auditoriumId = auditoriumId; }
    public LocalDateTime getShowTime() { return showTime; }
    public void setShowTime(LocalDateTime showTime) { this.showTime = showTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
