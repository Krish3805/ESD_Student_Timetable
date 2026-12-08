package com.iiitb.studenttimetable.dto;

public record AdminEnrollmentSummaryDto(
        Integer enrollmentId,
        Integer studentId,
        String rollNumber,
        String studentName,
        Integer courseId,
        String courseCode,
        String courseName,
        String comments
) {
}
