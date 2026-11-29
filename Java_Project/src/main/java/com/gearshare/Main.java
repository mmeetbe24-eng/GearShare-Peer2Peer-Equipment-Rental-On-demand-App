package com.gearshare;

import com.gearshare.config.AppConfig;
import com.gearshare.dao.BookingDAO;
import com.gearshare.dao.DatabaseConnection;
import com.gearshare.dao.EquipmentDAO;
import com.gearshare.dao.UserDAO;
import com.gearshare.observer.EmailNotificationService;
import com.gearshare.observer.InAppNotificationService;
import com.gearshare.server.WebServer;
import com.gearshare.service.BookingService;
import com.gearshare.service.EquipmentService;
import com.gearshare.service.PricingService;
import com.gearshare.ui.ConsoleUI;
import com.gearshare.util.LoggerUtil;

import java.awt.Desktop;
import java.net.URI;
import java.util.logging.Logger;

/**
 * Main Application Bootstrapper for GearShare.
 * Cohesively ties together:
 * - Unit 1: OOP & Domain Hierarchy
 * - Unit 2: Collections, Exception Handling, Dynamic Pricing
 * - Unit 3: File IO, Configuration Properties, System Logging
 * - Unit 4: SQLite Database Initialization & DAO Pattern
 * - Unit 5: Interactive Web Server & UI Launch
 */
public class Main {
    private static final Logger logger = LoggerUtil.getLogger(Main.class);

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("       GEARSHARE: PEER-TO-PEER EQUIPMENT RENTAL SYSTEM         ");
        System.out.println("          UCS553 Enterprise Core Java Application              ");
        System.out.println("===============================================================");

        // 1. Unit 3: Load Configuration
        AppConfig.loadConfig();
        LoggerUtil.setupLogger();
        logger.info("Starting GearShare Application version " + AppConfig.getProperty("app.version", "1.0.0"));

        // 2. Unit 4: Initialize SQLite JDBC Schema and Seed Data
        DatabaseConnection.initializeSchema();

        // 3. Instantiate Data Access Objects (DAO Pattern)
        EquipmentDAO equipmentDAO = new EquipmentDAO();
        BookingDAO bookingDAO = new BookingDAO();
        UserDAO userDAO = new UserDAO();

        // 4. Instantiate Business Services
        PricingService pricingService = new PricingService();
        EquipmentService equipmentService = new EquipmentService(equipmentDAO);
        BookingService bookingService = new BookingService(bookingDAO, equipmentDAO, pricingService);

        // 5. Unit 1: Register Observers for Decoupled Notifications
        EmailNotificationService emailNotifier = new EmailNotificationService();
        InAppNotificationService inAppNotifier = new InAppNotificationService();
        bookingService.registerObserver(emailNotifier);
        bookingService.registerObserver(inAppNotifier);
        logger.info("Observer Pattern: Registered EmailNotificationService and InAppNotificationService.");

        // 6. Start Embedded Web Application Server (Dynamic PORT for Cloud/Render)
        String envPort = System.getenv("PORT");
        int port = (envPort != null && !envPort.isEmpty()) ? Integer.parseInt(envPort) : AppConfig.getInt("server.port", 8080);
        try {
            WebServer webServer = new WebServer(port, equipmentService, bookingService, pricingService);
            webServer.start();

            System.out.println("\n---------------------------------------------------------------");
            System.out.println(">>> GEARSHARE WEB APP IS LIVE AT PORT: " + port);
            System.out.println("---------------------------------------------------------------");

            // Attempt to automatically open the default browser on Windows (headless-safe)
            try {
                if (!java.awt.GraphicsEnvironment.isHeadless() && Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI("http://localhost:" + port));
                }
            } catch (Exception ignored) {}

            // Check if running in cloud / non-interactive environment
            if (System.console() != null) {
                // Interactive terminal
                ConsoleUI console = new ConsoleUI(equipmentService, bookingService, pricingService);
                console.start();
                webServer.stop();
            } else {
                // Cloud / background daemon: keep running
                logger.info("Running in cloud daemon mode. Web server listening...");
                Thread.currentThread().join();
            }
        } catch (Exception e) {
            logger.severe("Could not launch web server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
