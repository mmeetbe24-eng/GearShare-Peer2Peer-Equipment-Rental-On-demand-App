package com.gearshare.observer;

import com.gearshare.util.LoggerUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Unit 1: Concrete Observer 2 - Collects live in-app notifications and toast event stream.
 */
public class InAppNotificationService implements BookingObserver {
    private static final Logger logger = LoggerUtil.getLogger(InAppNotificationService.class);
    private final List<BookingEvent> eventHistory = new ArrayList<>();

    @Override
    public synchronized void onBookingStatusChanged(BookingEvent event) {
        eventHistory.add(event);
        String toast = String.format("[IN-APP TOAST] Pushed live notification for %s: Status set to %s.",
                event.getBooking().getBookingId(), event.getNewStatus());
        logger.info(toast);
    }

    public synchronized List<BookingEvent> getEventHistory() {
        return Collections.unmodifiableList(new ArrayList<>(eventHistory));
    }
}
