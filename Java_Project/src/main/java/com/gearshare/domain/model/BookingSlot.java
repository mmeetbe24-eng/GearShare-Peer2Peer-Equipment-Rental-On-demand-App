package com.gearshare.domain.model;

import com.gearshare.domain.enums.BookingStatus;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Unit 1 & 2: Encapsulated Calendar Slot representing an equipment reservation.
 * Contains the crucial non-overlapping logic to prevent double-booking.
 */
public class BookingSlot implements Serializable {
    private static final long serialVersionUID = 1L;

    private String slotId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String renterId;
    private BookingStatus status;

    public BookingSlot(String slotId, LocalDate startDate, LocalDate endDate, String renterId, BookingStatus status) {
        this.slotId = slotId;
        this.startDate = Objects.requireNonNull(startDate, "startDate cannot be null");
        this.endDate = Objects.requireNonNull(endDate, "endDate cannot be null");
        this.renterId = renterId;
        this.status = status;
    }

    public String getSlotId() { return slotId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getRenterId() { return renterId; }
    public BookingStatus getStatus() { return status; }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    /**
     * Unit 2 (Utility & Logic): Determines if a requested date range collides with this slot.
     * Condition: Overlaps if NOT (requested is completely after OR completely before).
     */
    public boolean overlapsWith(LocalDate requestedStart, LocalDate requestedEnd) {
        if (this.status == BookingStatus.REJECTED || this.status == BookingStatus.CANCELLED) {
            return false; // Inactive slots do not conflict
        }
        return !requestedStart.isAfter(this.endDate) && !requestedEnd.isBefore(this.startDate);
    }

    @Override
    public String toString() {
        return String.format("Slot[%s to %s, %s]", startDate, endDate, status);
    }
}
