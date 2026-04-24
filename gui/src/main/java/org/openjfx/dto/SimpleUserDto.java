package org.openjfx.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

/**
 * Упрощенный DTO для пользователя
 * Соответствует серверному com.example.dto.SimpleUserDto
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimpleUserDto {
    private UUID id;
    private String username;
    private String fullName;
    private String role;

    public SimpleUserDto() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
