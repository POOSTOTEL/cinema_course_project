package org.openjfx.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

/**
 * Упрощенный DTO для фильма (без циклических зависимостей)
 * Соответствует серверному com.example.dto.SimpleMovieDto
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimpleMovieDto {
    private UUID id;
    private String title;
    private int duration;

    public SimpleMovieDto() {
    }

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
}
