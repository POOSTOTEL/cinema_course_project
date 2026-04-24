package org.openjfx.dto.request;

import java.math.BigDecimal;

/**
 * DTO для создания фильма
 */
public class CreateMovieRequest {

    private String name;
    private int durationMinutes;
    private BigDecimal price;

    // Конструкторы
    public CreateMovieRequest() {
    }

    public CreateMovieRequest(String name, int durationMinutes, BigDecimal price) {
        this.name = name;
        this.durationMinutes = durationMinutes;
        this.price = price;
    }

    // Getters и Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
