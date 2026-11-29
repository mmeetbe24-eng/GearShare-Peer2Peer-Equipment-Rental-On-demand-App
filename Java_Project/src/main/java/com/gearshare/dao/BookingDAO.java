package com.gearshare.dao;

import com.gearshare.domain.enums.BookingStatus;
import com.gearshare.domain.model.Booking;
import com.gearshare.domain.model.BookingSlot;
import com.gearshare.util.LoggerUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Unit 4: Booking DAO demonstrating JDBC Transaction Management (commit and rollback).
 */
public class BookingDAO {
    private static final Logger logger = LoggerUtil.getLogger(BookingDAO.class);

    /**
     * Inserts a Booking and its corresponding BookingSlot atomically inside a single JDBC Transaction.
     */
    public void createBookingWithSlot(Booking booking) throws SQLException {
        String insertBookingSql = """
            INSERT INTO bookings (booking_id, item_id, renter_id, owner_id, start_date, end_date,
                                  rental_fee, security_deposit, total_amount, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
        """;

        String insertSlotSql = """
            INSERT INTO booking_slots (slot_id, item_id, start_date, end_date, renter_id, status)
            VALUES (?, ?, ?, ?, ?, ?);
        """;

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            // Start Transaction Management
            conn.setAutoCommit(false);

            try (PreparedStatement stmtBooking = conn.prepareStatement(insertBookingSql);
                 PreparedStatement stmtSlot = conn.prepareStatement(insertSlotSql)) {

                // 1. Insert Booking Record
                stmtBooking.setString(1, booking.getBookingId());
                stmtBooking.setString(2, booking.getItemId());
                stmtBooking.setString(3, booking.getRenterId());
                stmtBooking.setString(4, booking.getOwnerId());
                stmtBooking.setString(5, booking.getStartDate().toString());
                stmtBooking.setString(6, booking.getEndDate().toString());
                stmtBooking.setDouble(7, booking.getRentalFee());
                stmtBooking.setDouble(8, booking.getSecurityDeposit());
                stmtBooking.setDouble(9, booking.getTotalAmount());
                stmtBooking.setString(10, booking.getStatus().name());
                stmtBooking.executeUpdate();

                // 2. Insert Calendar Booking Slot
                String slotId = "SLOT-" + booking.getBookingId().replace("BK-", "");
                stmtSlot.setString(1, slotId);
                stmtSlot.setString(2, booking.getItemId());
                stmtSlot.setString(3, booking.getStartDate().toString());
                stmtSlot.setString(4, booking.getEndDate().toString());
                stmtSlot.setString(5, booking.getRenterId());
                stmtSlot.setString(6, booking.getStatus().name());
                stmtSlot.executeUpdate();

                // Commit Transaction
                conn.commit();
                logger.info(String.format("Transaction COMMITTED: Booking %s and Slot %s saved atomically.",
                        booking.getBookingId(), slotId));
            } catch (SQLException ex) {
                // Rollback on any failure
                conn.rollback();
                logger.severe("Transaction ROLLED BACK due to error: " + ex.getMessage());
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    public List<Booking> findAll() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY start_date DESC;";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.severe("BookingDAO.findAll error: " + e.getMessage());
        }
        return list;
    }

    public Optional<Booking> findById(String bookingId) {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?;";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, bookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.severe("BookingDAO.findById error: " + e.getMessage());
        }
        return Optional.empty();
    }

    public void updateStatus(String bookingId, BookingStatus newStatus) throws SQLException {
        String sqlBooking = "UPDATE bookings SET status = ? WHERE booking_id = ?;";
        String sqlSlot = "UPDATE booking_slots SET status = ? WHERE slot_id = ?;";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt1 = conn.prepareStatement(sqlBooking);
                 PreparedStatement stmt2 = conn.prepareStatement(sqlSlot)) {
                stmt1.setString(1, newStatus.name());
                stmt1.setString(2, bookingId);
                stmt1.executeUpdate();

                String slotId = "SLOT-" + bookingId.replace("BK-", "");
                stmt2.setString(1, newStatus.name());
                stmt2.setString(2, slotId);
                stmt2.executeUpdate();

                conn.commit();
                logger.info("Updated status for booking " + bookingId + " to " + newStatus);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        return new Booking(
            rs.getString("booking_id"),
            rs.getString("item_id"),
            rs.getString("renter_id"),
            rs.getString("owner_id"),
            LocalDate.parse(rs.getString("start_date")),
            LocalDate.parse(rs.getString("end_date")),
            rs.getDouble("rental_fee"),
            rs.getDouble("security_deposit"),
            rs.getDouble("total_amount"),
            BookingStatus.valueOf(rs.getString("status"))
        );
    }
}
