package org.openjfx.model;

import java.util.UUID;

public class Movie {
    private UUID id;
    private String title;
    private int duration; // in minutes

    public Movie() {
    }

    public Movie(UUID id, String title, int duration) {
        this.id = id;
        this.title = title;
        this.duration = duration;
    }

    // Getters and setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    @Override
    public String toString() {
        return title + " (" + duration + " мин)";
    }
}
