package com.iiitb.studenttimetable.dto;

public record FacultySummaryDto(
        Integer employeeId,
        String fullName,
        String title,
        String email,
        String departmentName
) {
}
