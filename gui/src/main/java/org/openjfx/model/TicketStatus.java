package org.openjfx.model;

/**
 * SessionStatus - статусы записей (клиентская копия серверного enum)
 */
public enum TicketStatus {
    BOOKED, PAID, CANCELLED;

    public String getDisplayName() {
        switch (this) {
            case BOOKED:
                return "Забронирована";
            case PAID:
                return "Оплачена";
            case CANCELLED:
                return "Отменена";
            default:
                return "Неизвестно";
        }
    }
}
