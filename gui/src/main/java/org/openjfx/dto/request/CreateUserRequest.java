package org.openjfx.dto.request;

import java.util.List;
import java.util.UUID;

public class CreateUserRequest {
    private String username;
    private String password;
    private String role;
    private String fullName;
    private String email;
    private String phone;

    // Дополнительные поля (не используются в текущей версии)
    private String specialization;
    private List<UUID> movieIds;

    public CreateUserRequest() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public List<UUID> getMovieIds() {
        return movieIds;
    }

    public void setMovieIds(List<UUID> movieIds) {
        this.movieIds = movieIds;
    }
}
