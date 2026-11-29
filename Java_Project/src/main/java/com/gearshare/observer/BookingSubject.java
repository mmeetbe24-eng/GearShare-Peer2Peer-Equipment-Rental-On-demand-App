package com.gearshare.observer;

/**
 * Unit 1: Subject Interface in the Observer Pattern.
 */
public interface BookingSubject {
    void registerObserver(BookingObserver observer);
    void removeObserver(BookingObserver observer);
    void notifyObservers(BookingEvent event);
}
