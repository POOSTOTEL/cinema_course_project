package org.openjfx.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Ticket {
    private UUID id;
    private UUID sessionId;
    private String clientName;
    private String clientPhone;
    private int seatRow;
    private int seatNumber;
    private String status;  // Используем String для совместимости с DTO
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Детали сеанса (для отображения в таблицах)
    private Session session;

    public Ticket() {
    }

    public Ticket(UUID id, UUID sessionId, String clientName, String clientPhone,
                  int seatRow, int seatNumber, String status) {
        this.id = id;
        this.sessionId = sessionId;
        this.clientName = clientName;
        this.clientPhone = clientPhone;
        this.seatRow = seatRow;
        this.seatNumber = seatNumber;
        this.status = status;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public void setSessionId(UUID sessionId) {
        this.sessionId = sessionId;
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

    public int getSeatRow() {
        return seatRow;
    }

    public void setSeatRow(int seatRow) {
        this.seatRow = seatRow;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    @Override
    public String toString() {
        return "Билет: ряд " + seatRow + ", место " + seatNumber + 
               " (" + clientName + ", " + status + ")";
    }
}

