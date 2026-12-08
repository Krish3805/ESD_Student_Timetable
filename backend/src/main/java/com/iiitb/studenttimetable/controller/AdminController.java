package com.iiitb.studenttimetable.controller;

import com.iiitb.studenttimetable.dto.*;
import com.iiitb.studenttimetable.security.AuthenticatedUser;
import com.iiitb.studenttimetable.service.AdminManagementService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST endpoints reserved exclusively for ADMIN users to inspect student timetables,
 * manage course enrollments, manage schedules/rooms, assign faculty, and administer RBAC accounts.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class AdminController {

    private final AdminManagementService adminManagementService;

    public AdminController(AdminManagementService adminManagementService) {
        this.adminManagementService = adminManagementService;
    }

    @GetMapping("/overview")
    public ResponseEntity<AdminOverviewDto> getOverview() {
        return ResponseEntity.ok(adminManagementService.getOverview());
    }

    @GetMapping("/students/{studentId}/timetable")
    public ResponseEntity<StudentTimetableResponse> getStudentTimetable(
            @PathVariable @Positive(message = "studentId must be a positive integer.") Integer studentId
    ) {
        return ResponseEntity.ok(adminManagementService.getStudentTimetable(studentId));
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<StudentCourseDetailDto> getCourseDetails(
            @PathVariable @Positive(message = "courseId must be a positive integer.") Integer courseId
    ) {
        return ResponseEntity.ok(adminManagementService.getCourseDetails(courseId));
    }

    @PostMapping("/enrollments")
    public ResponseEntity<AdminEnrollmentSummaryDto> enrollStudent(@Valid @RequestBody EnrollStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminManagementService.enrollStudent(request));
    }

    @DeleteMapping("/enrollments/{enrollmentId}")
    public ResponseEntity<Map<String, Object>> removeEnrollment(
            @PathVariable @Positive(message = "enrollmentId must be a positive integer.") Integer enrollmentId
    ) {
        adminManagementService.removeEnrollment(enrollmentId);
        return ResponseEntity.ok(Map.of("deleted", true, "enrollmentId", enrollmentId));
    }

    @PostMapping("/schedules")
    public ResponseEntity<ScheduleSlotDto> createSchedule(@Valid @RequestBody CreateScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminManagementService.createSchedule(request));
    }

    @DeleteMapping("/schedules/{scheduleId}")
    public ResponseEntity<Map<String, Object>> deleteSchedule(
            @PathVariable @Positive(message = "scheduleId must be a positive integer.") Integer scheduleId
    ) {
        adminManagementService.deleteSchedule(scheduleId);
        return ResponseEntity.ok(Map.of("deleted", true, "scheduleId", scheduleId));
    }

    @PostMapping("/faculty-courses")
    public ResponseEntity<Map<String, Object>> assignFaculty(@Valid @RequestBody AssignFacultyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminManagementService.assignFaculty(request));
    }

    @PostMapping("/users")
    public ResponseEntity<UserProfileResponse> createUser(@Valid @RequestBody CreateUserAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminManagementService.createUserAccount(request));
    }

    @PatchMapping("/users/{userId}")
    public ResponseEntity<UserProfileResponse> updateUser(
            @PathVariable @Positive(message = "userId must be a positive integer.") Integer userId,
            @Valid @RequestBody UpdateUserRoleRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        return ResponseEntity.ok(adminManagementService.updateUserAccount(userId, request, actor));
    }
}
