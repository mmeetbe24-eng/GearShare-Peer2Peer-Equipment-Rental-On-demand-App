package com.gearshare.exception;

/**
 * Unit 2: Base Custom Exception in the GearShare exception hierarchy.
 */
public class GearShareException extends Exception {
    private static final long serialVersionUID = 1L;

    public GearShareException(String message) {
        super(message);
    }

    public GearShareException(String message, Throwable cause) {
        super(message, cause);
    }
}
