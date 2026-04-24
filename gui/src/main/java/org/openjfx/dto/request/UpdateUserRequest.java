package org.openjfx.dto.request;

import java.util.List;
import java.util.UUID;

public class UpdateUserRequest {
    private String fullName;
    private String email;
    private String phone;

    // Дополнительные поля для роли SPECIALIST
    private String specialization;
    private List<UUID> movieIds;

    public UpdateUserRequest() {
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
