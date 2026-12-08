package com.iiitb.studenttimetable.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateScheduleRequest(
        @NotNull(message = "courseId is required.")
        @Positive(message = "courseId must be positive.")
        Integer courseId,

        @NotBlank(message = "day is required (MONDAY..SATURDAY).")
        @Size(max = 20, message = "day cannot exceed 20 characters.")
        String day,

        @NotBlank(message = "time is required in HH:mm - HH:mm format.")
        @Size(max = 40, message = "time cannot exceed 40 characters.")
        String time,

        @NotBlank(message = "room is required.")
        @Size(max = 30, message = "room cannot exceed 30 characters.")
        String room,

        @NotBlank(message = "building is required.")
        @Size(max = 80, message = "building cannot exceed 80 characters.")
        String building
) {
}
