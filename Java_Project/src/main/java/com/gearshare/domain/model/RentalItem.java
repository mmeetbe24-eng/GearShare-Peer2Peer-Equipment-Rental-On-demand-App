package com.gearshare.domain.model;

import com.gearshare.domain.enums.AssetCategory;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Unit 1: Abstract Class representing the Base Equipment Listing.
 * Demonstrates:
 * - Encapsulation (protected fields with public getters)
 * - Abstract method calculateSecurityDeposit() for Polymorphism
 * - Generic Collection (List<BookingSlot>)
 * - Serializable for Unit 3 data persistence
 */
public abstract class RentalItem implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String itemId;
    protected String title;
    protected String description;
    protected String ownerId;
    protected AssetCategory category;
    protected double baseDailyRate;
    protected double replacementValue;
    protected List<BookingSlot> bookedSlots;

    public RentalItem(String itemId, String title, String description, String ownerId, 
                      AssetCategory category, double baseDailyRate, double replacementValue) {
        this.itemId = Objects.requireNonNull(itemId, "itemId cannot be null");
        this.title = Objects.requireNonNull(title, "title cannot be null");
        this.description = description;
        this.ownerId = ownerId;
        this.category = category;
        this.baseDailyRate = baseDailyRate;
        this.replacementValue = replacementValue;
        this.bookedSlots = new ArrayList<>();
    }

    // Abstract method to be overridden polymorphically by subclasses
    public abstract double calculateSecurityDeposit();

    // Check availability against all confirmed slots
    public boolean isAvailable(LocalDate start, LocalDate end) {
        for (BookingSlot slot : bookedSlots) {
            if (slot.overlapsWith(start, end)) {
                return false;
            }
        }
        return true;
    }

    public void addBookingSlot(BookingSlot slot) {
        this.bookedSlots.add(slot);
    }

    // Getters and Setters
    public String getItemId() { return itemId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getOwnerId() { return ownerId; }
    public AssetCategory getCategory() { return category; }
    public double getBaseDailyRate() { return baseDailyRate; }
    public double getReplacementValue() { return replacementValue; }
    public List<BookingSlot> getBookedSlots() { return Collections.unmodifiableList(bookedSlots); }

    public void setTitle(String title) { this.title = title; }
    public void setBaseDailyRate(double baseDailyRate) { this.baseDailyRate = baseDailyRate; }
    public void setReplacementValue(double replacementValue) { this.replacementValue = replacementValue; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RentalItem that)) return false;
        return Objects.equals(itemId, that.itemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemId);
    }

    @Override
    public String toString() {
        return String.format("%s - %s ($%.2f/day)", itemId, title, baseDailyRate);
    }
}
