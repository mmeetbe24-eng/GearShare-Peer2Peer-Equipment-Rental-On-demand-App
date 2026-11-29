package com.gearshare.dao;

import com.gearshare.domain.enums.AssetCategory;
import com.gearshare.domain.enums.BookingStatus;
import com.gearshare.domain.model.*;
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
 * Unit 4: Data Access Object for Equipment using PreparedStatement, ResultSet,
 * and polymorphic row mapping.
 */
public class EquipmentDAO {
    private static final Logger logger = LoggerUtil.getLogger(EquipmentDAO.class);

    public List<RentalItem> findAll() {
        List<RentalItem> items = new ArrayList<>();
        String sql = "SELECT * FROM equipment;";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                RentalItem item = mapPolymorphicRow(rs);
                loadBookingSlots(conn, item);
                items.add(item);
            }
        } catch (SQLException e) {
            logger.severe("EquipmentDAO.findAll error: " + e.getMessage());
        }
        return items;
    }

    public Optional<RentalItem> findById(String itemId) {
        String sql = "SELECT * FROM equipment WHERE item_id = ?;";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, itemId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    RentalItem item = mapPolymorphicRow(rs);
                    loadBookingSlots(conn, item);
                    return Optional.of(item);
                }
            }
        } catch (SQLException e) {
            logger.severe("EquipmentDAO.findById error: " + e.getMessage());
        }
        return Optional.empty();
    }

    public void insert(RentalItem item) throws SQLException {
        String sql = """
            INSERT INTO equipment (item_id, title, description, owner_id, category, base_daily_rate,
                                   replacement_value, fragile_sensors, shutter_count, operating_hours,
                                   requires_license, license_plate, mileage_limit)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.getItemId());
            stmt.setString(2, item.getTitle());
            stmt.setString(3, item.getDescription());
            stmt.setString(4, item.getOwnerId());
            stmt.setString(5, item.getCategory().name());
            stmt.setDouble(6, item.getBaseDailyRate());
            stmt.setDouble(7, item.getReplacementValue());

            if (item instanceof ElectronicsAsset e) {
                stmt.setInt(8, e.isFragileSensors() ? 1 : 0);
                stmt.setInt(9, e.getShutterCount());
                stmt.setInt(10, 0);
                stmt.setInt(11, 0);
                stmt.setString(12, null);
                stmt.setDouble(13, 0);
            } else if (item instanceof MachineryAsset m) {
                stmt.setInt(8, 0);
                stmt.setInt(9, 0);
                stmt.setInt(10, m.getOperatingHours());
                stmt.setInt(11, m.isRequiresOperatorLicense() ? 1 : 0);
                stmt.setString(12, null);
                stmt.setDouble(13, 0);
            } else if (item instanceof VehicleAsset v) {
                stmt.setInt(8, 0);
                stmt.setInt(9, 0);
                stmt.setInt(10, 0);
                stmt.setInt(11, 0);
                stmt.setString(12, v.getLicensePlate());
                stmt.setDouble(13, v.getMileageLimitPerDay());
            }

            stmt.executeUpdate();
            logger.info("Inserted new equipment item into SQLite: " + item.getItemId());
        }
    }

    private void loadBookingSlots(Connection conn, RentalItem item) {
        String sql = "SELECT slot_id, start_date, end_date, renter_id, status FROM booking_slots WHERE item_id = ?;";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.getItemId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BookingSlot slot = new BookingSlot(
                        rs.getString("slot_id"),
                        LocalDate.parse(rs.getString("start_date")),
                        LocalDate.parse(rs.getString("end_date")),
                        rs.getString("renter_id"),
                        BookingStatus.valueOf(rs.getString("status"))
                    );
                    item.addBookingSlot(slot);
                }
            }
        } catch (SQLException e) {
            logger.warning("Could not load slots for item " + item.getItemId() + ": " + e.getMessage());
        }
    }

    private RentalItem mapPolymorphicRow(ResultSet rs) throws SQLException {
        String id = rs.getString("item_id");
        String title = rs.getString("title");
        String desc = rs.getString("description");
        String owner = rs.getString("owner_id");
        AssetCategory cat = AssetCategory.valueOf(rs.getString("category"));
        double rate = rs.getDouble("base_daily_rate");
        double repVal = rs.getDouble("replacement_value");

        return switch (cat) {
            case ELECTRONICS -> new ElectronicsAsset(id, title, desc, owner, rate, repVal,
                    rs.getInt("fragile_sensors") == 1, rs.getInt("shutter_count"));
            case MACHINERY -> new MachineryAsset(id, title, desc, owner, rate, repVal,
                    rs.getInt("operating_hours"), rs.getInt("requires_license") == 1);
            case VEHICLE -> new VehicleAsset(id, title, desc, owner, rate, repVal,
                    rs.getString("license_plate"), rs.getDouble("mileage_limit"));
        };
    }
}
