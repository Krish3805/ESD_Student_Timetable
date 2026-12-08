package com.iiitb.studenttimetable.controller;

import com.iiitb.studenttimetable.dto.StudentCourseDetailDto;
import com.iiitb.studenttimetable.dto.StudentTimetableResponse;
import com.iiitb.studenttimetable.exception.ForbiddenAccessException;
import com.iiitb.studenttimetable.security.AuthenticatedUser;
import com.iiitb.studenttimetable.service.StudentTimetableService;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for authenticated Students to view their personal timetable and selected course details.
 */
@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
@Validated
public class StudentTimetableController {

    private final StudentTimetableService studentTimetableService;

    public StudentTimetableController(StudentTimetableService studentTimetableService) {
        this.studentTimetableService = studentTimetableService;
    }

    @GetMapping("/timetable")
    public ResponseEntity<StudentTimetableResponse> getMyTimetable(@AuthenticationPrincipal AuthenticatedUser principal) {
        Integer studentId = requireStudentId(principal);
        return ResponseEntity.ok(studentTimetableService.getStudentTimetable(studentId));
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<StudentCourseDetailDto> getCourseDetails(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable @Positive(message = "courseId must be a positive integer.") Integer courseId
    ) {
        Integer studentId = requireStudentId(principal);
        return ResponseEntity.ok(studentTimetableService.getCourseDetailForStudent(studentId, courseId));
    }

    private Integer requireStudentId(AuthenticatedUser principal) {
        if (principal == null || principal.studentId() == null) {
            throw new ForbiddenAccessException(
                    "STUDENT_PROFILE_MISSING",
                    "No Student record is linked to your Google account. Contact an administrator."
            );
        }
        return principal.studentId();
    }
}
