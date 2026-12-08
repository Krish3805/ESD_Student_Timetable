package com.iiitb.studenttimetable;

import com.iiitb.studenttimetable.exception.BadRequestException;
import com.iiitb.studenttimetable.service.TimeSlotUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotUtilsUnitTest {

    @Test
    void normalizeAndValidateDayAcceptsValidDaysCaseInsensitively() {
        assertEquals("MONDAY", TimeSlotUtils.normalizeAndValidateDay("  monday "));
        assertEquals("SATURDAY", TimeSlotUtils.normalizeAndValidateDay("Saturday"));
    }

    @Test
    void normalizeAndValidateDayRejectsSundayAndBlank() {
        BadRequestException sundayEx = assertThrows(BadRequestException.class,
                () -> TimeSlotUtils.normalizeAndValidateDay("SUNDAY"));
        assertEquals("INVALID_DAY", sundayEx.getErrorCode());

        BadRequestException blankEx = assertThrows(BadRequestException.class,
                () -> TimeSlotUtils.normalizeAndValidateDay("  "));
        assertEquals("INVALID_DAY", blankEx.getErrorCode());
    }

    @Test
    void parseAndNormalizeTimeRangeFormatsValidAndRejectsInvalidRanges() {
        var range = TimeSlotUtils.parseAndNormalizeTimeRange("9:30-11:00");
        assertEquals("09:30 - 11:00", range.formatted());

        BadRequestException formatEx = assertThrows(BadRequestException.class,
                () -> TimeSlotUtils.parseAndNormalizeTimeRange("09:30 to 11:00"));
        assertEquals("INVALID_TIME_SLOT", formatEx.getErrorCode());

        BadRequestException orderEx = assertThrows(BadRequestException.class,
                () -> TimeSlotUtils.parseAndNormalizeTimeRange("14:00 - 12:00"));
        assertEquals("INVALID_TIME_RANGE", orderEx.getErrorCode());

        BadRequestException equalEx = assertThrows(BadRequestException.class,
                () -> TimeSlotUtils.parseAndNormalizeTimeRange("10:00 - 10:00"));
        assertEquals("INVALID_TIME_RANGE", equalEx.getErrorCode());
    }

    @Test
    void overlapsDetectsTrueIntervalCollisionsAndAllowsTouchingBoundaries() {
        assertTrue(TimeSlotUtils.overlaps("MONDAY", "09:30 - 11:00", "MONDAY", "10:30 - 12:00"));
        assertFalse(TimeSlotUtils.overlaps("MONDAY", "09:30 - 11:00", "MONDAY", "11:00 - 12:30"));
        assertFalse(TimeSlotUtils.overlaps("MONDAY", "09:30 - 11:00", "TUESDAY", "09:30 - 11:00"));
    }
}
