package com.gearshare.ui;

import com.gearshare.dao.BookingDAO;
import com.gearshare.dao.EquipmentDAO;
import com.gearshare.domain.enums.AssetCategory;
import com.gearshare.domain.model.Booking;
import com.gearshare.domain.model.RentalItem;
import com.gearshare.exception.ScheduleCollisionException;
import com.gearshare.service.BookingService;
import com.gearshare.service.EquipmentService;
import com.gearshare.service.PricingService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Unit 1 & 2: Interactive Console CLI for quick terminal testing.
 */
public class ConsoleUI {
    private final EquipmentService equipmentService;
    private final BookingService bookingService;
    private final PricingService pricingService;

    public ConsoleUI(EquipmentService equipmentService, BookingService bookingService, PricingService pricingService) {
        this.equipmentService = equipmentService;
        this.bookingService = bookingService;
        this.pricingService = pricingService;
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n=======================================================");
            System.out.println("  GEARSHARE P2P EQUIPMENT RENTAL - CONSOLE INTERFACE   ");
            System.out.println("=======================================================");
            System.out.println("1. View All Equipment Listings");
            System.out.println("2. Filter Equipment by Category");
            System.out.println("3. Calculate Dynamic Quote");
            System.out.println("4. Request Equipment Booking (Test Collision Guard)");
            System.out.println("5. View All Bookings");
            System.out.println("6. Exit");
            System.out.print("Select an option [1-6]: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> listAllEquipment();
                case "2" -> filterByCategory(scanner);
                case "3" -> calculateQuote(scanner);
                case "4" -> makeBooking(scanner);
                case "5" -> listBookings();
                case "6" -> {
                    System.out.println("Exiting Console UI. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option, please choose between 1 and 6.");
            }
        }
    }

    private void listAllEquipment() {
        System.out.println("\n--- EQUIPMENT CATALOG ---");
        List<RentalItem> items = equipmentService.getAllEquipment();
        for (RentalItem item : items) {
            System.out.printf("[%s] %-35s | Cat: %-11s | Rate: $%-6.2f/day | Deposit: $%.2f%n",
                    item.getItemId(), item.getTitle(), item.getCategory(), item.getBaseDailyRate(), item.calculateSecurityDeposit());
        }
    }

    private void filterByCategory(Scanner scanner) {
        System.out.print("Enter category (ELECTRONICS, MACHINERY, VEHICLE): ");
        String catStr = scanner.nextLine().trim().toUpperCase();
        try {
            AssetCategory cat = AssetCategory.valueOf(catStr);
            List<RentalItem> list = equipmentService.filterByCategory(cat);
            System.out.printf("\n--- Found %d items in %s ---%n", list.size(), cat);
            for (RentalItem item : list) {
                System.out.printf("[%s] %s ($%.2f/day)%n", item.getItemId(), item.getTitle(), item.getBaseDailyRate());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Unknown category. Please enter ELECTRONICS, MACHINERY, or VEHICLE.");
        }
    }

    private void calculateQuote(Scanner scanner) {
        System.out.print("Enter Item ID (e.g. EL-8829): ");
        String itemId = scanner.nextLine().trim();
        var itemOpt = equipmentService.getEquipmentById(itemId);
        if (itemOpt.isEmpty()) {
            System.out.println("Item not found: " + itemId);
            return;
        }

        System.out.print("Enter Start Date (YYYY-MM-DD): ");
        LocalDate start = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("Enter End Date (YYYY-MM-DD): ");
        LocalDate end = LocalDate.parse(scanner.nextLine().trim());

        try {
            var quote = pricingService.calculateQuote(itemOpt.get(), start, end);
            System.out.println("\n--- DYNAMIC RENTAL QUOTE ---");
            System.out.printf("Total Days: %d (Weekend Days: %d, Weekday Days: %d)%n",
                    quote.totalDays(), quote.weekendDays(), quote.weekdayDays());
            System.out.printf("Weekday Base: $%.2f%n", quote.weekdayTotal());
            System.out.printf("Weekend Surge (+20%%): $%.2f%n", quote.weekendTotal());
            System.out.printf("Long-Term Discount: -$%.2f%n", quote.longTermDiscount());
            System.out.printf("Net Rental Fee: $%.2f%n", quote.netRentalFee());
            System.out.printf("Polymorphic Security Deposit: $%.2f%n", quote.securityDeposit());
            System.out.printf("GRAND TOTAL: $%.2f%n", quote.grandTotal());
        } catch (Exception e) {
            System.out.println("Error calculating quote: " + e.getMessage());
        }
    }

    private void makeBooking(Scanner scanner) {
        System.out.print("Enter Item ID (e.g. EL-8829): ");
        String itemId = scanner.nextLine().trim();
        System.out.print("Enter Start Date (YYYY-MM-DD): ");
        LocalDate start = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("Enter End Date (YYYY-MM-DD): ");
        LocalDate end = LocalDate.parse(scanner.nextLine().trim());

        try {
            Booking b = bookingService.createBooking(itemId, "USR-201", start, end);
            System.out.println("\nSUCCESS! Booking created: " + b.getBookingId());
            System.out.println("State: " + b.getStatus() + " | Total Amount: $" + b.getTotalAmount());
        } catch (ScheduleCollisionException sce) {
            System.out.println("\n[ERROR: 409 CONFLICT] Schedule Collision Detected!");
            System.out.println(sce.getMessage());
        } catch (Exception e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    private void listBookings() {
        System.out.println("\n--- ALL BOOKING RECORDS ---");
        List<Booking> list = bookingService.getAllBookings();
        if (list.isEmpty()) {
            System.out.println("No bookings found in database.");
            return;
        }
        for (Booking b : list) {
            System.out.printf("[%s] Item: %s | Dates: %s to %s | Fee: $%.2f | Deposit: $%.2f | Status: %s%n",
                    b.getBookingId(), b.getItemId(), b.getStartDate(), b.getEndDate(),
                    b.getRentalFee(), b.getSecurityDeposit(), b.getStatus());
        }
    }
}
