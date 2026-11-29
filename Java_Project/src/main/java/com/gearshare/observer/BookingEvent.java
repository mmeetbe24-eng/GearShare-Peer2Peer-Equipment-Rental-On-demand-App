package com.gearshare.observer;

import com.gearshare.domain.enums.BookingStatus;
import com.gearshare.domain.model.Booking;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Unit 1: Event object passed to observers when a booking state changes.
 */
public class BookingEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Booking booking;
    private final BookingStatus previousStatus;
    private final BookingStatus newStatus;
    private final LocalDateTime timestamp;
    private final String description;

    public BookingEvent(Booking booking, BookingStatus previousStatus, BookingStatus newStatus, String description) {
        this.booking = booking;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.timestamp = LocalDateTime.now();
        this.description = description;
    }

    public Booking getBooking() { return booking; }
    public BookingStatus getPreviousStatus() { return previousStatus; }
    public BookingStatus getNewStatus() { return newStatus; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return String.format("[%s] Event for Booking %s: %s -> %s (%s)",
                timestamp, booking.getBookingId(), previousStatus, newStatus, description);
    }
}
