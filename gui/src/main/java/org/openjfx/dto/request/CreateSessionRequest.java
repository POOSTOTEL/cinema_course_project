package org.openjfx.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.UUID;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO для создания записи на прием
 */
public class CreateSessionRequest {

    private UUID hallId;
    private UUID movieId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate date;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
    private LocalTime time;

    private String clientName;
    private String clientPhone;
    private String clientEmail;

    // Конструкторы
    public CreateSessionRequest() {
    }

    public CreateSessionRequest(UUID hallId, UUID movieId, LocalDate date, LocalTime time) {
        this.hallId = hallId;
        this.movieId = movieId;
        this.date = date;
        this.time = time;
    }

    // Getters и Setters
    public UUID getHallId() {
        return hallId;
    }

    public void setHallId(UUID hallId) {
        this.hallId = hallId;
    }

    public UUID getMovieId() {
        return movieId;
    }

    public void setMovieId(UUID movieId) {
        this.movieId = movieId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientPhone() {
        return clientPhone;
    }

    public void setClientPhone(String clientPhone) {
        this.clientPhone = clientPhone;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }
}
