package model;

import java.time.LocalDateTime;

public class Movie {
    private int id;
    private String title;
    private String language;
    private int durationMin;
    private String certification;
    private String status;
    private LocalDateTime createdAt;

    // constructors, getters, setters
    public Movie() {}
    public Movie(String title, String language, int durationMin, String certification) {
        this.title = title; this.language = language; this.durationMin = durationMin; this.certification = certification;
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }

    // getters and setters...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public int getDurationMin() { return durationMin; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }
    public String getCertification() { return certification; }
    public void setCertification(String certification) { this.certification = certification; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
