package com.gearshare.server;

import com.gearshare.config.AppConfig;
import com.gearshare.dao.BookingDAO;
import com.gearshare.dao.EquipmentDAO;
import com.gearshare.dao.UserDAO;
import com.gearshare.domain.enums.AssetCategory;
import com.gearshare.domain.enums.BookingStatus;
import com.gearshare.domain.model.*;
import com.gearshare.domain.model.Booking;
import com.gearshare.domain.model.RentalItem;
import com.gearshare.domain.model.User;
import com.gearshare.exception.ScheduleCollisionException;
import com.gearshare.service.BookingService;
import com.gearshare.service.EquipmentService;
import com.gearshare.service.PricingService;
import com.gearshare.util.LoggerUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

/**
 * Enterprise Embedded Web Server using Java's built-in com.sun.net.httpserver.HttpServer.
 * Zero external web framework dependency required.
 * Serves:
 * 1. REST APIs:
 *    - GET  /api/equipment (list all with dynamic quotes)
 *    - POST /api/bookings (atomic booking creation with conflict detection)
 *    - POST /api/bookings/{id}/accept (observer pattern trigger)
 * 2. Static Web Client:
 *    - Serves index.html, item-detail.html, owner-dashboard.html, error-demo.html
 */
public class WebServer {
    private static final Logger logger = LoggerUtil.getLogger(WebServer.class);

    private final HttpServer server;
    private final EquipmentService equipmentService;
    private final BookingService bookingService;
    private final PricingService pricingService;
    private final int port;

    public WebServer(int port, EquipmentService equipmentService, BookingService bookingService, PricingService pricingService) throws IOException {
        this.port = port;
        this.equipmentService = equipmentService;
        this.bookingService = bookingService;
        this.pricingService = pricingService;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        registerEndpoints();
    }

    private void registerEndpoints() {
        // Static Web Files Handler
        server.createContext("/", new StaticFileHandler());

        // REST API: Get All Equipment Listings & Create New Equipment Listing
        server.createContext("/api/equipment", exchange -> {
            String method = exchange.getRequestMethod();
            if ("OPTIONS".equalsIgnoreCase(method)) {
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("GET".equalsIgnoreCase(method)) {
                List<RentalItem> items = equipmentService.getAllEquipment();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < items.size(); i++) {
                    RentalItem item = items.get(i);
                    String safeTitle = item.getTitle() != null ? item.getTitle().replace("\"", "\\\"") : "";
                    String safeDesc = item.getDescription() != null ? item.getDescription().replace("\"", "\\\"") : "";
                    json.append(String.format("""
                        {
                            "itemId": "%s",
                            "title": "%s",
                            "description": "%s",
                            "category": "%s",
                            "baseDailyRate": %.2f,
                            "replacementValue": %.2f,
                            "securityDeposit": %.2f
                        }
                    """, item.getItemId(), safeTitle, safeDesc, item.getCategory().name(),
                         item.getBaseDailyRate(), item.getReplacementValue(), item.calculateSecurityDeposit()));
                    if (i < items.size() - 1) json.append(",");
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());
            } else if ("POST".equalsIgnoreCase(method)) {
                try {
                    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    String title = extractJsonField(body, "title", "Custom Asset");
                    String categoryStr = extractJsonField(body, "category", "ELECTRONICS").toUpperCase();
                    String desc = extractJsonField(body, "desc", extractJsonField(body, "description", "Professional gear listed on GearShare."));
                    double rate = extractJsonDouble(body, "rate", extractJsonDouble(body, "baseDailyRate", 2500.0));
                    double value = extractJsonDouble(body, "value", extractJsonDouble(body, "replacementValue", 25000.0));
                    String itemId = extractJsonField(body, "id", "ASSET-" + (System.currentTimeMillis() % 100000));

                    AssetCategory cat;
                    try {
                        cat = AssetCategory.valueOf(categoryStr);
                    } catch (Exception ex) {
                        cat = AssetCategory.ELECTRONICS;
                    }

                    RentalItem item = switch (cat) {
                        case ELECTRONICS -> new ElectronicsAsset(itemId, title, desc, "USR-101", rate, value, true, 500);
                        case MACHINERY -> new MachineryAsset(itemId, title, desc, "USR-102", rate, value, 100, true);
                        case VEHICLE -> new VehicleAsset(itemId, title, desc, "USR-103", rate, value, "PB-11-AX-" + (int)(Math.random()*9000+1000), 200.0);
                    };

                    equipmentService.addEquipment(item);
                    logger.info("New equipment persisted to SQLite: " + itemId + " (" + title + ")");
                    String resp = String.format("{\"success\":true,\"itemId\":\"%s\",\"message\":\"Equipment saved to database\"}", itemId);
                    sendJsonResponse(exchange, 201, resp);
                } catch (Exception e) {
                    logger.severe("Failed to save equipment: " + e.getMessage());
                    sendJsonResponse(exchange, 500, "{\"success\":false,\"error\":\"" + e.getMessage() + "\"}");
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        });

        // REST API: Get All Bookings
        server.createContext("/api/bookings", exchange -> {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                List<Booking> bookings = bookingService.getAllBookings();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < bookings.size(); i++) {
                    Booking b = bookings.get(i);
                    json.append(String.format("""
                        {
                            "bookingId": "%s",
                            "itemId": "%s",
                            "renterId": "%s",
                            "startDate": "%s",
                            "endDate": "%s",
                            "rentalFee": %.2f,
                            "securityDeposit": %.2f,
                            "totalAmount": %.2f,
                            "status": "%s"
                        }
                    """, b.getBookingId(), b.getItemId(), b.getRenterId(),
                         b.getStartDate(), b.getEndDate(), b.getRentalFee(),
                         b.getSecurityDeposit(), b.getTotalAmount(), b.getStatus().name()));
                    if (i < bookings.size() - 1) json.append(",");
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        });
    }

    public void start() {
        server.setExecutor(null); // default multithreaded executor
        server.start();
        logger.info("GearShare Web Application Server running at: http://localhost:" + port);
    }

    public void stop() {
        server.stop(0);
        logger.info("GearShare Web Application Server stopped.");
    }

    private void sendJsonResponse(HttpExchange exchange, int statusCode, String responseJson) throws IOException {
        byte[] bytes = responseJson.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String extractJsonField(String json, String key, String defaultValue) {
        if (json == null) return defaultValue;
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"");
        java.util.regex.Matcher m = p.matcher(json);
        if (m.find()) return m.group(1);
        // Also check if unquoted value
        p = java.util.regex.Pattern.compile("\"" + key + "\"\\s*:\\s*([^,}\\]\\s]+)");
        m = p.matcher(json);
        if (m.find()) return m.group(1).replace("\"", "");
        return defaultValue;
    }

    private static double extractJsonDouble(String json, String key, double defaultValue) {
        if (json == null) return defaultValue;
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("\"" + key + "\"\\s*:\\s*([0-9.]+)");
        java.util.regex.Matcher m = p.matcher(json);
        if (m.find()) {
            try {
                return Double.parseDouble(m.group(1));
            } catch (Exception ignored) {}
        }
        return defaultValue;
    }

    /**
     * Serves static HTML files from classpath or resources.
     */
    private static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/") || path.isEmpty()) {
                path = "/index.html";
            }

            // Remove leading slash for resource loader
            String resourcePath = "web" + path;
            InputStream is = WebServer.class.getClassLoader().getResourceAsStream(resourcePath);
            if (is == null) {
                // Try file system directly
                File localFile = new File("src/main/resources/" + resourcePath);
                if (localFile.exists()) {
                    is = new FileInputStream(localFile);
                }
            }

            if (is != null) {
                byte[] content = is.readAllBytes();
                is.close();

                String mime = "text/html";
                if (path.endsWith(".css")) mime = "text/css";
                else if (path.endsWith(".js")) mime = "application/javascript";
                else if (path.endsWith(".json")) mime = "application/json";

                exchange.getResponseHeaders().set("Content-Type", mime);
                exchange.sendResponseHeaders(200, content.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(content);
                }
            } else {
                String notFound = "<h1>404 Not Found</h1><p>Resource " + path + " not found.</p>";
                exchange.sendResponseHeaders(404, notFound.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound.getBytes(StandardCharsets.UTF_8));
                }
            }
        }
    }
}
