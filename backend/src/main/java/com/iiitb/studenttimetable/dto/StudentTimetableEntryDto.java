package com.iiitb.studenttimetable.dto;

import java.util.List;

public record StudentTimetableEntryDto(
        Integer scheduleId,
        Integer courseId,
        String courseCode,
        String courseName,
        String day,
        String time,
        String room,
        String building,
        Integer credits,
        Integer year,
        String term,
        List<String> facultyNames,
        List<SpecialisationSummaryDto> specialisations
) {
}
