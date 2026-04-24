package org.openjfx.model;

import java.math.BigDecimal;
import java.util.UUID;
import java.time.LocalDateTime;

public class Session {
    private UUID id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal ticketPrice;

    private Hall hall;
    private Movie movie;

    public Session() {
    }

    // Getters and setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(BigDecimal ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public Hall getHall() {
        return hall;
    }

    public void setHall(Hall hall) {
        this.hall = hall;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    @Override
    public String toString() {
        String movieTitle = (movie != null) ? movie.getTitle() : "Неизвестно";
        String hallName = (hall != null) ? hall.getName() : "Неизвестно";
        return movieTitle + " в " + hallName + " (" + startTime + ")";
    }
}
