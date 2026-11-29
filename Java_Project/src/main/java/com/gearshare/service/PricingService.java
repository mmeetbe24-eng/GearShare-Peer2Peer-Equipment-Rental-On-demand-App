package com.gearshare.service;

import com.gearshare.config.AppConfig;
import com.gearshare.domain.model.RentalItem;
import com.gearshare.exception.InvalidDateRangeException;
import com.gearshare.util.DateUtil;
import java.time.LocalDate;

/**
 * Unit 1 & 2: Dynamic Pricing Engine.
 * Calculates rental fees factoring weekend surges and multi-day discounts,
 * combined with polymorphic security deposit holds.
 */
public class PricingService {

    public record RentalQuote(
        String itemId,
        long totalDays,
        int weekendDays,
        long weekdayDays,
        double baseDailyRate,
        double weekdayTotal,
        double weekendTotal,
        double grossRentalFee,
        double longTermDiscount,
        double netRentalFee,
        double securityDeposit,
        double grandTotal
    ) {}

    public RentalQuote calculateQuote(RentalItem item, LocalDate start, LocalDate end) throws InvalidDateRangeException {
        if (start == null || end == null) {
            throw new InvalidDateRangeException("Start date and end date cannot be null.");
        }
        if (end.isBefore(start)) {
            throw new InvalidDateRangeException("End date (" + end + ") cannot be before start date (" + start + ").");
        }

        long totalDays = DateUtil.calculateTotalDays(start, end);
        int weekendDays = DateUtil.countWeekendDays(start, end);
        long weekdayDays = totalDays - weekendDays;

        double baseRate = item.getBaseDailyRate();
        double surgeMultiplier = AppConfig.getDouble("pricing.weekend.surge.multiplier", 1.20);
        double discountPercentage = AppConfig.getDouble("pricing.longterm.discount.percentage", 0.10);
        int discountMinDays = AppConfig.getInt("pricing.longterm.discount.days", 7);

        double weekdayTotal = weekdayDays * baseRate;
        double weekendTotal = weekendDays * (baseRate * surgeMultiplier);
        double grossRentalFee = weekdayTotal + weekendTotal;

        double discount = 0.0;
        if (totalDays >= discountMinDays) {
            discount = grossRentalFee * discountPercentage;
        }
        double netRentalFee = grossRentalFee - discount;

        // Polymorphic deposit call
        double securityDeposit = item.calculateSecurityDeposit();
        double grandTotal = netRentalFee + securityDeposit;

        return new RentalQuote(
            item.getItemId(),
            totalDays,
            weekendDays,
            weekdayDays,
            round(baseRate),
            round(weekdayTotal),
            round(weekendTotal),
            round(grossRentalFee),
            round(discount),
            round(netRentalFee),
            round(securityDeposit),
            round(grandTotal)
        );
    }

    private double round(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
