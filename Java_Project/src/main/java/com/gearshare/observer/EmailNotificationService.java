package com.gearshare.observer;

import com.gearshare.util.LoggerUtil;
import java.util.logging.Logger;

/**
 * Unit 1: Concrete Observer 1 - Dispatches simulated email notifications with booking receipts.
 */
public class EmailNotificationService implements BookingObserver {
    private static final Logger logger = LoggerUtil.getLogger(EmailNotificationService.class);

    @Override
    public void onBookingStatusChanged(BookingEvent event) {
        String msg = String.format("""
            [EMAIL SERVICE] Sending Email Notification:
              To: Renter (%s) & Owner (%s)
              Subject: [GearShare] Booking Update: %s is now %s
              Details: %s
              Handover Code: GS-%d
            """,
            event.getBooking().getRenterId(),
            event.getBooking().getOwnerId(),
            event.getBooking().getBookingId(),
            event.getNewStatus(),
            event.getDescription(),
            Math.abs(event.getBooking().hashCode() % 9000) + 1000
        );
        logger.info(msg);
    }
}
