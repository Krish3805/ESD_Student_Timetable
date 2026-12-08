package com.iiitb.studenttimetable.dto;

import java.util.List;

public record AdminCatalogCourseDto(
        Integer courseId,
        String courseCode,
        String name,
        String description,
        Integer year,
        String term,
        Integer credits,
        Integer capacity,
        long enrolledCount,
        List<FacultySummaryDto> facultyMembers,
        List<SpecialisationSummaryDto> specialisations,
        List<DomainSummaryDto> eligibleDomains,
        List<ScheduleSlotDto> scheduleSlots
) {
}
