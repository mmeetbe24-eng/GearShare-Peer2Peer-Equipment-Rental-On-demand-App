package com.gearshare.exception;

/**
 * Unit 2: Custom Exception thrown when date ranges are logically invalid
 * (e.g., end date is before start date, or dates are in the past).
 */
public class InvalidDateRangeException extends GearShareException {
    private static final long serialVersionUID = 1L;

    public InvalidDateRangeException(String message) {
        super(message);
    }
}
