package com.iiitb.studenttimetable.dto;

public record ScheduleSlotDto(
        Integer scheduleId,
        String day,
        String time,
        String room,
        String building
) {
}
