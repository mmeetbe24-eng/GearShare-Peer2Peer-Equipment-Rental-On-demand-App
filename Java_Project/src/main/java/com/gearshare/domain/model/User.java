package com.gearshare.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Unit 1: User entity representing Renters and Equipment Owners.
 * Unit 3: Implements Serializable for object serialization.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private String fullName;
    private String email;
    private String phone;
    private String role; // "OWNER" or "RENTER"
    private double rating;

    public User(String userId, String fullName, String email, String phone, String role, double rating) {
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.rating = rating;
    }

    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public double getRating() { return rating; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setRating(double rating) { this.rating = rating; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return String.format("User[%s, %s (%s), Rating: %.1f]", userId, fullName, role, rating);
    }
}
