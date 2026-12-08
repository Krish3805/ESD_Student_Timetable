package com.iiitb.studenttimetable.dto;

public record SpecialisationSummaryDto(
        Integer specialisationId,
        String code,
        String name,
        String description,
        Integer year,
        Integer creditsRequired
) {
}
