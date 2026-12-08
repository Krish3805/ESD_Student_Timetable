package com.iiitb.studenttimetable.service;

import com.iiitb.studenttimetable.exception.BadRequestException;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Normalizes, validates, sorts, and detects interval overlaps across weekly timetable day/time slots.
 */
public final class TimeSlotUtils {

    private static final List<String> ORDERED_DAYS = List.of(
            "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"
    );

    private static final Pattern TIME_RANGE_PATTERN =
            Pattern.compile("^(\\d{1,2}:\\d{2})\\s*-\\s*(\\d{1,2}:\\d{2})$");

    private static final DateTimeFormatter FLEX_TIME = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter CANON_TIME = DateTimeFormatter.ofPattern("HH:mm");

    private TimeSlotUtils() {
    }

    public static String normalizeAndValidateDay(String rawDay) {
        if (rawDay == null || rawDay.isBlank()) {
            throw new BadRequestException("INVALID_DAY", "Day is required (MONDAY through SATURDAY).");
        }
        String normalized = rawDay.trim().toUpperCase(Locale.ROOT);
        if (!ORDERED_DAYS.contains(normalized)) {
            throw new BadRequestException(
                    "INVALID_DAY",
                    "Invalid day '" + rawDay + "'. Allowed values: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY."
            );
        }
        return normalized;
    }

    public static TimeRange parseAndNormalizeTimeRange(String rawTime) {
        if (rawTime == null || rawTime.isBlank()) {
            throw new BadRequestException("INVALID_TIME_SLOT", "Time slot is required in 'HH:mm - HH:mm' format.");
        }
        Matcher matcher = TIME_RANGE_PATTERN.matcher(rawTime.trim());
        if (!matcher.matches()) {
            throw new BadRequestException(
                    "INVALID_TIME_SLOT",
                    "Invalid time format '" + rawTime + "'. Expected 'HH:mm - HH:mm' (e.g., 09:30 - 11:00)."
            );
        }
        LocalTime start;
        LocalTime end;
        try {
            start = LocalTime.parse(matcher.group(1), FLEX_TIME);
            end = LocalTime.parse(matcher.group(2), FLEX_TIME);
        } catch (DateTimeParseException ex) {
            throw new BadRequestException(
                    "INVALID_TIME_SLOT",
                    "Invalid clock time in '" + rawTime + "'. Hours must be 00-23 and minutes 00-59."
            );
        }

        if (!start.isBefore(end)) {
            throw new BadRequestException(
                    "INVALID_TIME_RANGE",
                    "End time must be strictly after start time in '" + rawTime + "'."
            );
        }

        String formatted = start.format(CANON_TIME) + " - " + end.format(CANON_TIME);
        return new TimeRange(start, end, formatted);
    }

    public static boolean overlaps(String dayA, String timeA, String dayB, String timeB) {
        if (dayA == null || dayB == null || !dayA.equalsIgnoreCase(dayB)) {
            return false;
        }
        TimeRange a = parseAndNormalizeTimeRange(timeA);
        TimeRange b = parseAndNormalizeTimeRange(timeB);
        return a.start().isBefore(b.end()) && b.start().isBefore(a.end());
    }

    public static int dayOrder(String day) {
        if (day == null) {
            return Integer.MAX_VALUE;
        }
        int idx = ORDERED_DAYS.indexOf(day.trim().toUpperCase(Locale.ROOT));
        return idx >= 0 ? idx : Integer.MAX_VALUE;
    }

    public static int startMinutes(String time) {
        try {
            TimeRange range = parseAndNormalizeTimeRange(time);
            return range.start().getHour() * 60 + range.start().getMinute();
        } catch (BadRequestException ex) {
            return Integer.MAX_VALUE;
        }
    }

    public record TimeRange(LocalTime start, LocalTime end, String formatted) {
    }
}
