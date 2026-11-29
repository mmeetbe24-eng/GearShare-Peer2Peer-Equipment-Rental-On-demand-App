package com.gearshare.exception;

import java.time.LocalDate;

/**
 * Unit 2: Custom Checked Exception thrown when a double-booking schedule collision occurs.
 * Corresponds to HTTP 409 Conflict in enterprise APIs.
 */
public class ScheduleCollisionException extends GearShareException {
    private static final long serialVersionUID = 1L;

    private final String itemId;
    private final LocalDate requestedStart;
    private final LocalDate requestedEnd;

    public ScheduleCollisionException(String itemId, LocalDate start, LocalDate end) {
        super(String.format("Equipment schedule collision detected for item '%s' across requested dates %s to %s.",
                itemId, start, end));
        this.itemId = itemId;
        this.requestedStart = start;
        this.requestedEnd = end;
    }

    public String getItemId() { return itemId; }
    public LocalDate getRequestedStart() { return requestedStart; }
    public LocalDate getRequestedEnd() { return requestedEnd; }
}
