package com.iiitb.studenttimetable.dto;

public record DomainSummaryDto(
        Integer domainId,
        String program,
        String batch,
        String qualification
) {
}
