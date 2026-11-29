package com.gearshare.domain.enums;

/**
 * Unit 1 & 2: Booking status lifecycle states.
 */
public enum BookingStatus {
    PENDING("Awaiting Owner Approval"),
    CONFIRMED("Approved & Escrow Locked"),
    COMPLETED("Equipment Returned & Deposit Released"),
    REJECTED("Rejected by Owner"),
    CANCELLED("Cancelled by Renter");

    private final String description;

    BookingStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
