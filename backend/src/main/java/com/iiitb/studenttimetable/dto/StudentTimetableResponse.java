package com.iiitb.studenttimetable.dto;

import java.util.List;

public record StudentTimetableResponse(
        StudentProfileSummaryDto student,
        int selectedCourseCount,
        int totalEnrolledCredits,
        int scheduledSessionCount,
        List<StudentCourseDetailDto> selectedCourses,
        List<StudentTimetableEntryDto> timetableEntries,
        List<StudentCourseDetailDto> unscheduledCourses
) {
}
