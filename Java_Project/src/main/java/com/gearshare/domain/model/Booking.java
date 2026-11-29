package com.gearshare.domain.model;

import com.gearshare.domain.enums.BookingStatus;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Unit 1 & 2: Comprehensive Booking record holding financial and scheduling details.
 * Implements Serializable for persistence and backups.
 */
public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bookingId;
    private String itemId;
    private String renterId;
    private String ownerId;
    private LocalDate startDate;
    private LocalDate endDate;
    private double rentalFee;
    private double securityDeposit;
    private double totalAmount;
    private BookingStatus status;

    public Booking(String bookingId, String itemId, String renterId, String ownerId,
                   LocalDate startDate, LocalDate endDate, double rentalFee, 
                   double securityDeposit, double totalAmount, BookingStatus status) {
        this.bookingId = Objects.requireNonNull(bookingId, "bookingId cannot be null");
        this.itemId = Objects.requireNonNull(itemId, "itemId cannot be null");
        this.renterId = Objects.requireNonNull(renterId, "renterId cannot be null");
        this.ownerId = ownerId;
        this.startDate = Objects.requireNonNull(startDate, "startDate cannot be null");
        this.endDate = Objects.requireNonNull(endDate, "endDate cannot be null");
        this.rentalFee = rentalFee;
        this.securityDeposit = securityDeposit;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public String getBookingId() { return bookingId; }
    public String getItemId() { return itemId; }
    public String getRenterId() { return renterId; }
    public String getOwnerId() { return ownerId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public double getRentalFee() { return rentalFee; }
    public double getSecurityDeposit() { return securityDeposit; }
    public double getTotalAmount() { return totalAmount; }
    public BookingStatus getStatus() { return status; }

    public void setStatus(BookingStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Booking[%s: Item %s, %s to %s, Fee: $%.2f, Deposit: $%.2f, Status: %s]",
                bookingId, itemId, startDate, endDate, rentalFee, securityDeposit, status);
    }
}
