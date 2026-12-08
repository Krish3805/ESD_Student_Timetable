package com.iiitb.studenttimetable.dto;

import java.util.List;

public record AdminOverviewDto(
        List<StudentProfileSummaryDto> students,
        List<AdminCatalogCourseDto> courses,
        List<FacultySummaryDto> faculty,
        List<SpecialisationSummaryDto> specialisations,
        List<AdminEnrollmentSummaryDto> enrollments,
        List<UserProfileResponse> userAccounts
) {
}
