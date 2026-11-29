package com.gearshare.service;

import com.gearshare.dao.BookingDAO;
import com.gearshare.dao.EquipmentDAO;
import com.gearshare.domain.enums.BookingStatus;
import com.gearshare.domain.model.Booking;
import com.gearshare.domain.model.RentalItem;
import com.gearshare.exception.InvalidDateRangeException;
import com.gearshare.exception.ScheduleCollisionException;
import com.gearshare.observer.BookingEvent;
import com.gearshare.observer.BookingObserver;
import com.gearshare.observer.BookingSubject;
import com.gearshare.util.LoggerUtil;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;

/**
 * Unit 1 & 2 & 4: Core Booking Service coordinating:
 * - Double-booking detection & throwing custom ScheduleCollisionException
 * - Subject in the Observer Pattern (notifying registered listeners)
 * - Atomic persistence via BookingDAO transactions
 */
public class BookingService implements BookingSubject {
    private static final Logger logger = LoggerUtil.getLogger(BookingService.class);

    private final BookingDAO bookingDAO;
    private final EquipmentDAO equipmentDAO;
    private final PricingService pricingService;
    private final List<BookingObserver> observers = new ArrayList<>();

    public BookingService(BookingDAO bookingDAO, EquipmentDAO equipmentDAO, PricingService pricingService) {
        this.bookingDAO = bookingDAO;
        this.equipmentDAO = equipmentDAO;
        this.pricingService = pricingService;
    }

    @Override
    public synchronized void registerObserver(BookingObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public synchronized void removeObserver(BookingObserver observer) {
        observers.remove(observer);
    }

    @Override
    public synchronized void notifyObservers(BookingEvent event) {
        for (BookingObserver observer : observers) {
            observer.onBookingStatusChanged(event);
        }
    }

    /**
     * Request a booking with real-time schedule conflict verification.
     * Throws ScheduleCollisionException if collision occurs.
     */
    public synchronized Booking createBooking(String itemId, String renterId, LocalDate start, LocalDate end)
            throws ScheduleCollisionException, InvalidDateRangeException, SQLException {

        RentalItem item = equipmentDAO.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment item not found: " + itemId));

        // 1. Verify Date Range & Past Date Prevention
        LocalDate today = LocalDate.now();
        if (start.isBefore(today)) {
            logger.warning("Invalid booking rejected: Start date " + start + " is in the past. Today is " + today);
            throw new InvalidDateRangeException("Booking start date (" + start + ") cannot be in the past. Earliest allowed date is today (" + today + ").");
        }
        if (end.isBefore(start)) {
            throw new InvalidDateRangeException("Booking end date (" + end + ") cannot precede start date (" + start + ").");
        }
        long durationDays = java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1;
        if (durationDays > 90) {
            throw new InvalidDateRangeException("Single rental window cannot exceed maximum 90 days threshold. Requested: " + durationDays + " days.");
        }

        // 2. Concurrency & Double-Booking Check
        if (!item.isAvailable(start, end)) {
            logger.warning(String.format("Double-booking attempt rejected: Item %s is already reserved between %s and %s",
                    itemId, start, end));
            throw new ScheduleCollisionException(itemId, start, end);
        }

        // 3. Compute Dynamic Quote
        PricingService.RentalQuote quote = pricingService.calculateQuote(item, start, end);

        // 4. Create Booking Entity
        String bookingId = "BK-" + (System.currentTimeMillis() % 100000);
        Booking booking = new Booking(
            bookingId,
            itemId,
            renterId,
            item.getOwnerId(),
            start,
            end,
            quote.netRentalFee(),
            quote.securityDeposit(),
            quote.grandTotal(),
            BookingStatus.PENDING
        );

        // 5. Persist inside JDBC transaction
        bookingDAO.createBookingWithSlot(booking);

        // 6. Notify Observers of New Request
        BookingEvent event = new BookingEvent(booking, null, BookingStatus.PENDING,
                "New booking request submitted and placed in escrow hold.");
        notifyObservers(event);

        return booking;
    }

    public synchronized void acceptBooking(String bookingId) throws SQLException {
        Booking booking = bookingDAO.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        BookingStatus oldStatus = booking.getStatus();
        bookingDAO.updateStatus(bookingId, BookingStatus.CONFIRMED);
        booking.setStatus(BookingStatus.CONFIRMED);

        // Notify Observers
        BookingEvent event = new BookingEvent(booking, oldStatus, BookingStatus.CONFIRMED,
                "Owner accepted booking. Slot locked and confirmation dispatched.");
        notifyObservers(event);
    }

    public synchronized void rejectBooking(String bookingId) throws SQLException {
        Booking booking = bookingDAO.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        BookingStatus oldStatus = booking.getStatus();
        bookingDAO.updateStatus(bookingId, BookingStatus.REJECTED);
        booking.setStatus(BookingStatus.REJECTED);

        // Notify Observers
        BookingEvent event = new BookingEvent(booking, oldStatus, BookingStatus.REJECTED,
                "Owner rejected booking. Escrow authorization released.");
        notifyObservers(event);
    }

    public List<Booking> getAllBookings() {
        return bookingDAO.findAll();
    }
}
