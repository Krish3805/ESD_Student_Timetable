package com.iiitb.studenttimetable.dto;

import java.util.List;

public record StudentCourseDetailDto(
        Integer enrollmentId,
        Integer courseId,
        String courseCode,
        String courseName,
        String description,
        Integer year,
        String term,
        Integer credits,
        Integer capacity,
        long enrolledCount,
        String enrollmentComments,
        List<FacultySummaryDto> facultyMembers,
        List<SpecialisationSummaryDto> specialisations,
        List<DomainSummaryDto> eligibleDomains,
        List<ScheduleSlotDto> scheduleSlots
) {
}
