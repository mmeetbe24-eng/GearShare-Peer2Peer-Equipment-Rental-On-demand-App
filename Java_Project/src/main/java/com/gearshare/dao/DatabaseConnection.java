package com.gearshare.dao;

import com.gearshare.config.AppConfig;
import com.gearshare.util.LoggerUtil;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

/**
 * Unit 4: Centralized JDBC Database Connection Manager.
 * Uses SQLite (zero external installation, standard JDBC architecture).
 * Creates schema and pre-populates initial seed data automatically.
 */
public class DatabaseConnection {
    private static final Logger logger = LoggerUtil.getLogger(DatabaseConnection.class);
    private static final String DEFAULT_URL = "jdbc:sqlite:gearshare.db";

    public static Connection getConnection() throws SQLException {
        String url = AppConfig.getProperty("db.url", DEFAULT_URL);
        try {
            // Explicitly load SQLite JDBC Driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            logger.warning("SQLite JDBC Driver not found in Classpath, proceeding with DriverManager: " + e.getMessage());
        }
        return DriverManager.getConnection(url);
    }

    /**
     * Initializes the relational database schema if tables do not exist.
     */
    public static void initializeSchema() {
        String usersTable = """
            CREATE TABLE IF NOT EXISTS users (
                user_id TEXT PRIMARY KEY,
                full_name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                phone TEXT,
                role TEXT NOT NULL,
                rating REAL DEFAULT 5.0
            );
        """;

        String equipmentTable = """
            CREATE TABLE IF NOT EXISTS equipment (
                item_id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                description TEXT,
                owner_id TEXT NOT NULL,
                category TEXT NOT NULL,
                base_daily_rate REAL NOT NULL,
                replacement_value REAL NOT NULL,
                fragile_sensors INTEGER DEFAULT 0,
                shutter_count INTEGER DEFAULT 0,
                operating_hours INTEGER DEFAULT 0,
                requires_license INTEGER DEFAULT 0,
                license_plate TEXT,
                mileage_limit REAL DEFAULT 0,
                FOREIGN KEY (owner_id) REFERENCES users(user_id)
            );
        """;

        String slotsTable = """
            CREATE TABLE IF NOT EXISTS booking_slots (
                slot_id TEXT PRIMARY KEY,
                item_id TEXT NOT NULL,
                start_date TEXT NOT NULL,
                end_date TEXT NOT NULL,
                renter_id TEXT NOT NULL,
                status TEXT NOT NULL,
                FOREIGN KEY (item_id) REFERENCES equipment(item_id),
                FOREIGN KEY (renter_id) REFERENCES users(user_id)
            );
        """;

        String bookingsTable = """
            CREATE TABLE IF NOT EXISTS bookings (
                booking_id TEXT PRIMARY KEY,
                item_id TEXT NOT NULL,
                renter_id TEXT NOT NULL,
                owner_id TEXT NOT NULL,
                start_date TEXT NOT NULL,
                end_date TEXT NOT NULL,
                rental_fee REAL NOT NULL,
                security_deposit REAL NOT NULL,
                total_amount REAL NOT NULL,
                status TEXT NOT NULL,
                FOREIGN KEY (item_id) REFERENCES equipment(item_id),
                FOREIGN KEY (renter_id) REFERENCES users(user_id)
            );
        """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(usersTable);
            stmt.execute(equipmentTable);
            stmt.execute(slotsTable);
            stmt.execute(bookingsTable);
            logger.info("Database schema verified and initialized successfully.");
            seedInitialData(conn);
        } catch (SQLException e) {
            logger.severe("Database initialization error: " + e.getMessage());
        }
    }

    private static void seedInitialData(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            // Check if users already seeded
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM users;");
            if (rs.next() && rs.getInt(1) > 0) {
                return; // already seeded
            }

            // Seed Users
            stmt.execute("""
                INSERT INTO users VALUES
                ('USR-101', 'Studio Lumina', 'owner@studiolumina.com', '+91 98765 43210', 'OWNER', 4.9),
                ('USR-102', 'Apex Works Heavy Machinery', 'contact@apexworks.in', '+91 98111 22334', 'OWNER', 4.8),
                ('USR-103', 'Metro Fleet Services', 'dispatch@metrofleet.com', '+91 99887 76655', 'OWNER', 5.0),
                ('USR-201', 'Alex Mercer', 'renter.mercer@gmail.com', '+91 94567 12345', 'RENTER', 4.95);
            """);

            // Seed Equipment Items
            stmt.execute("""
                INSERT INTO equipment VALUES
                ('EL-8829', 'RED V-Raptor 8K VV Cinema Package', 'Flagship 8K large-format cinema camera with raw module and matte box.', 'USR-101', 'ELECTRONICS', 3500.0, 100000.0, 1, 1420, 0, 0, NULL, 0),
                ('MC-4410', 'CAT 301.8 Mini Hydraulic Excavator', 'Compact excavator ideal for trenching, utilities, and foundation prep.', 'USR-102', 'MACHINERY', 2800.0, 300000.0, 0, 0, 410, 1, NULL, 0),
                ('VH-9902', 'Ford F-450 Super Duty Dually Flatbed', 'Heavy-duty transport flatbed with gooseneck hitch and payload straps.', 'USR-103', 'VEHICLE', 2200.0, 150000.0, 0, 0, 0, 0, 'PB-11-AX-9902', 250.0),
                ('EL-7701', 'Sony FX3 Full-Frame Cinema Line Camera', '4K 120p compact cinema camera with XLR handle unit and prime lenses.', 'USR-101', 'ELECTRONICS', 2400.0, 280000.0, 1, 320, 0, 0, NULL, 0),
                ('MC-5502', 'JCB 3DX EcoXcellence Backhoe Loader', 'High-performance backhoe loader with 4WD, heavy digging bucket.', 'USR-102', 'MACHINERY', 3800.0, 3200000.0, 0, 0, 850, 1, NULL, 0);
            """);

            // Seed an existing confirmed booking slot to test collision detection (Nov 20 to Nov 22)
            stmt.execute("""
                INSERT INTO booking_slots VALUES
                ('SLOT-001', 'EL-8829', '2026-11-20', '2026-11-22', 'USR-201', 'CONFIRMED'),
                ('SLOT-002', 'MC-4410', '2026-11-15', '2026-11-18', 'USR-201', 'CONFIRMED');
            """);

            logger.info("Seed data inserted successfully into SQLite database.");
        } catch (SQLException e) {
            logger.warning("Could not complete initial data seeding: " + e.getMessage());
        }
    }
}
