package com.gearshare.observer;

/**
 * Unit 1: Observer Interface in the Gang-of-Four Observer Design Pattern.
 */
public interface BookingObserver {
    void onBookingStatusChanged(BookingEvent event);
}
