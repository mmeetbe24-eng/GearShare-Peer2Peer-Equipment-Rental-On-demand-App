package com.gearshare.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Unit 2: Utility class for LocalDate calculations, weekend counts, and formatting.
 */
public class DateUtil {
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static long calculateTotalDays(LocalDate start, LocalDate end) {
        if (start == null || end == null) return 0;
        return ChronoUnit.DAYS.between(start, end) + 1; // inclusive of end date
    }

    public static int countWeekendDays(LocalDate start, LocalDate end) {
        int weekendDays = 0;
        LocalDate current = start;
        while (!current.isAfter(end)) {
            DayOfWeek dow = current.getDayOfWeek();
            if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
                weekendDays++;
            }
            current = current.plusDays(1);
        }
        return weekendDays;
    }

    public static LocalDate parse(String dateStr) {
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }

    public static String format(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }
}
