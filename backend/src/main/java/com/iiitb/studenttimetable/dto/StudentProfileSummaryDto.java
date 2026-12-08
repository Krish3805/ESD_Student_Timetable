package com.iiitb.studenttimetable.dto;

import java.math.BigDecimal;

public record StudentProfileSummaryDto(
        Integer studentId,
        String rollNumber,
        String fullName,
        String email,
        BigDecimal cgpa,
        Integer totalCredits,
        Integer graduationYear,
        String program,
        String batch,
        String qualification,
        String primarySpecialisationCode,
        String primarySpecialisationName
) {
}
