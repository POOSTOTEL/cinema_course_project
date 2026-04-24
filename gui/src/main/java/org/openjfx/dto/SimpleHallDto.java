package org.openjfx.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

/**
 * Упрощенный DTO для зала
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimpleHallDto {
    private UUID id;
    private String name;

    public SimpleHallDto() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
