package com.iiitb.studenttimetable.service;

import com.iiitb.studenttimetable.dto.*;
import com.iiitb.studenttimetable.entity.*;
import com.iiitb.studenttimetable.exception.BadRequestException;
import com.iiitb.studenttimetable.exception.ConflictException;
import com.iiitb.studenttimetable.exception.ResourceNotFoundException;
import com.iiitb.studenttimetable.mapper.StudentTimetableMapper;
import com.iiitb.studenttimetable.repository.*;
import com.iiitb.studenttimetable.security.AuthenticatedUser;
import com.iiitb.studenttimetable.security.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Administrative service managing student enrollments, course schedules, faculty assignments,
 * and Google OAuth RBAC accounts with full clash, capacity, and integrity validation.
 */
@Service
public class AdminManagementService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EmployeeRepository employeeRepository;
    private final SpecialisationRepository specialisationRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final CourseDomainRepository courseDomainRepository;
    private final UserAccountRepository userAccountRepository;
    private final StudentTimetableService studentTimetableService;
    private final StudentTimetableMapper mapper;

    public AdminManagementService(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EmployeeRepository employeeRepository,
            SpecialisationRepository specialisationRepository,
            StudentCourseRepository studentCourseRepository,
            CourseScheduleRepository courseScheduleRepository,
            FacultyCourseRepository facultyCourseRepository,
            CourseDomainRepository courseDomainRepository,
            UserAccountRepository userAccountRepository,
            StudentTimetableService studentTimetableService,
            StudentTimetableMapper mapper
    ) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.employeeRepository = employeeRepository;
        this.specialisationRepository = specialisationRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.facultyCourseRepository = facultyCourseRepository;
        this.courseDomainRepository = courseDomainRepository;
        this.userAccountRepository = userAccountRepository;
        this.studentTimetableService = studentTimetableService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public AdminOverviewDto getOverview() {
        List<StudentProfileSummaryDto> students = studentRepository.findAllWithProfiles().stream()
                .map(mapper::toStudentProfile)
                .toList();

        List<Course> allCourses = courseRepository.findAllByOrderByCourseCodeAsc();
        List<Integer> courseIds = allCourses.stream().map(Course::getCourseId).toList();
        StudentTimetableService.CourseRelationIndex relations = studentTimetableService.loadCourseRelations(courseIds);

        List<StudentCourse> allEnrollments = studentCourseRepository.findAllWithDetails();
        Map<Integer, Long> enrollmentCounts = new HashMap<>();
        for (StudentCourse sc : allEnrollments) {
            enrollmentCounts.merge(sc.getCourse().getCourseId(), 1L, Long::sum);
        }

        List<AdminCatalogCourseDto> catalogCourses = allCourses.stream()
                .map(c -> {
                    Integer cid = c.getCourseId();
                    List<ScheduleSlotDto> slots = relations.rawSchedulesFor(cid).stream()
                            .map(mapper::toScheduleSlot)
                            .toList();
                    return new AdminCatalogCourseDto(
                            cid,
                            c.getCourseCode(),
                            c.getName(),
                            c.getDescription(),
                            c.getYear(),
                            c.getTerm(),
                            c.getCredits(),
                            c.getCapacity(),
                            enrollmentCounts.getOrDefault(cid, 0L),
                            relations.facultyFor(c),
                            relations.specialisationsFor(cid),
                            relations.domainsFor(cid),
                            slots
                    );
                })
                .toList();

        List<FacultySummaryDto> faculty = employeeRepository.findAllWithDepartment().stream()
                .map(mapper::toFacultySummary)
                .toList();

        List<SpecialisationSummaryDto> specialisations = specialisationRepository.findAll().stream()
                .map(mapper::toSpecialisationSummary)
                .toList();

        List<AdminEnrollmentSummaryDto> enrollments = allEnrollments.stream()
                .map(mapper::toAdminEnrollment)
                .toList();

        List<UserProfileResponse> users = userAccountRepository.findAllWithStudent().stream()
                .map(mapper::toUserProfile)
                .toList();

        return new AdminOverviewDto(students, catalogCourses, faculty, specialisations, enrollments, users);
    }

    @Transactional(readOnly = true)
    public StudentTimetableResponse getStudentTimetable(Integer studentId) {
        return studentTimetableService.getStudentTimetable(studentId);
    }

    @Transactional(readOnly = true)
    public StudentCourseDetailDto getCourseDetails(Integer courseId) {
        return studentTimetableService.getCourseDetailAsAdmin(courseId);
    }

    @Transactional
    public AdminEnrollmentSummaryDto enrollStudent(EnrollStudentRequest request) {
        Student student = studentRepository.findByIdWithProfile(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("STUDENT_NOT_FOUND", "Student with id " + request.studentId() + " was not found."));

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course with id " + request.courseId() + " was not found."));

        if (studentCourseRepository.existsByStudent_StudentIdAndCourse_CourseId(student.getStudentId(), course.getCourseId())) {
            throw new ConflictException(
                    "ALREADY_ENROLLED",
                    student.getRollNumber() + " is already enrolled in " + course.getCourseCode() + "."
            );
        }

        List<CourseDomain> allowedDomains = courseDomainRepository.findByCourseIds(List.of(course.getCourseId()));
        if (!allowedDomains.isEmpty() && allowedDomains.stream()
                .noneMatch(cd -> cd.getDomain().getDomainId().equals(student.getDomain().getDomainId()))) {
            throw new ConflictException(
                    "DOMAIN_NOT_ELIGIBLE",
                    student.getRollNumber() + " (" + student.getDomain().getProgram() + " "
                            + student.getDomain().getBatch() + ") is not eligible for " + course.getCourseCode() + "."
            );
        }

        long currentEnrollment = studentCourseRepository.countByCourse_CourseId(course.getCourseId());
        if (currentEnrollment >= course.getCapacity()) {
            throw new ConflictException(
                    "COURSE_CAPACITY_EXCEEDED",
                    "Course " + course.getCourseCode() + " has reached its maximum capacity of " + course.getCapacity() + " students."
            );
        }

        // Prevent enrolling a student into a course that overlaps their existing timetable slots
        List<CourseSchedule> targetSlots = courseScheduleRepository.findByCourseIds(List.of(course.getCourseId()));
        if (!targetSlots.isEmpty()) {
            List<StudentCourse> existingEnrollments = studentCourseRepository.findByStudentIdWithCourse(student.getStudentId());
            if (!existingEnrollments.isEmpty()) {
                List<Integer> existingCourseIds = existingEnrollments.stream()
                        .map(sc -> sc.getCourse().getCourseId())
                        .toList();
                List<CourseSchedule> existingSlots = courseScheduleRepository.findByCourseIds(existingCourseIds);
                for (CourseSchedule targetSlot : targetSlots) {
                    for (CourseSchedule existingSlot : existingSlots) {
                        if (TimeSlotUtils.overlaps(targetSlot.getDay(), targetSlot.getTime(), existingSlot.getDay(), existingSlot.getTime())) {
                            throw new ConflictException(
                                    "STUDENT_TIME_CONFLICT",
                                    "Timetable clash for " + student.getFullName() + ": " + course.getCourseCode()
                                            + " (" + targetSlot.getDay() + " " + targetSlot.getTime() + ") overlaps with already selected "
                                            + existingSlot.getCourse().getCourseCode() + " (" + existingSlot.getDay() + " " + existingSlot.getTime() + ")."
                            );
                        }
                    }
                }
            }
        }

        StudentCourse enrollment = new StudentCourse();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setComments(request.comments() != null && !request.comments().isBlank() ? request.comments().trim() : null);

        StudentCourse saved = studentCourseRepository.save(enrollment);
        return mapper.toAdminEnrollment(saved);
    }

    @Transactional
    public void removeEnrollment(Integer enrollmentId) {
        StudentCourse enrollment = studentCourseRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("ENROLLMENT_NOT_FOUND", "Enrollment with id " + enrollmentId + " was not found."));
        studentCourseRepository.delete(enrollment);
    }

    @Transactional
    public ScheduleSlotDto createSchedule(CreateScheduleRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course with id " + request.courseId() + " was not found."));

        String normalizedDay = TimeSlotUtils.normalizeAndValidateDay(request.day());
        TimeSlotUtils.TimeRange timeRange = TimeSlotUtils.parseAndNormalizeTimeRange(request.time());
        String normalizedTime = timeRange.formatted();
        String room = request.room().trim();
        String building = request.building().trim();

        // 1. Check room & building timetable overlaps on the same day
        List<CourseSchedule> sameDaySchedules = courseScheduleRepository.findByDayIgnoreCaseWithCourse(normalizedDay);
        for (CourseSchedule existing : sameDaySchedules) {
            if (existing.getRoom().equalsIgnoreCase(room)
                    && existing.getBuilding().equalsIgnoreCase(building)
                    && TimeSlotUtils.overlaps(normalizedDay, normalizedTime, existing.getDay(), existing.getTime())) {
                throw new ConflictException(
                        "ROOM_TIME_CONFLICT",
                        "Room " + room + " (" + building + ") is already booked on " + normalizedDay
                                + " during " + existing.getTime() + " by " + existing.getCourse().getCourseCode() + "."
                );
            }
        }

        // 2. Check faculty time overlaps across all faculty teaching this course
        List<FacultyCourse> courseFaculty = facultyCourseRepository.findAllByCourseIds(List.of(course.getCourseId()));
        for (FacultyCourse fc : courseFaculty) {
            Employee instructor = fc.getEmployee();
            List<Integer> instructorCourseIds = facultyCourseRepository.findByEmployeeId(instructor.getEmployeeId())
                    .stream()
                    .map(item -> item.getCourse().getCourseId())
                    .toList();
            if (!instructorCourseIds.isEmpty()) {
                for (CourseSchedule slot : courseScheduleRepository.findByCourseIds(instructorCourseIds)) {
                    if (TimeSlotUtils.overlaps(normalizedDay, normalizedTime, slot.getDay(), slot.getTime())) {
                        throw new ConflictException(
                                "FACULTY_TIME_CONFLICT",
                                "Faculty " + instructor.getFullName() + " already teaches "
                                        + slot.getCourse().getCourseCode() + " on " + slot.getDay() + " " + slot.getTime() + "."
                        );
                    }
                }
            }
        }

        // 3. Check timetable overlaps for students already enrolled in this course
        List<StudentCourse> enrolledStudents = studentCourseRepository.findByCourseIdWithStudent(course.getCourseId());
        for (StudentCourse enrollment : enrolledStudents) {
            Student student = enrollment.getStudent();
            List<Integer> studentCourseIds = studentCourseRepository.findByStudentIdWithCourse(student.getStudentId())
                    .stream()
                    .map(sc -> sc.getCourse().getCourseId())
                    .toList();
            for (CourseSchedule slot : courseScheduleRepository.findByCourseIds(studentCourseIds)) {
                if (TimeSlotUtils.overlaps(normalizedDay, normalizedTime, slot.getDay(), slot.getTime())) {
                    throw new ConflictException(
                            "STUDENT_TIME_CONFLICT",
                            "Enrolled student " + student.getRollNumber() + " (" + student.getFullName()
                                    + ") already has " + slot.getCourse().getCourseCode()
                                    + " on " + slot.getDay() + " " + slot.getTime() + "."
                    );
                }
            }
        }

        CourseSchedule schedule = new CourseSchedule();
        schedule.setCourse(course);
        schedule.setDay(normalizedDay);
        schedule.setTime(normalizedTime);
        schedule.setRoom(room);
        schedule.setBuilding(building);

        CourseSchedule saved = courseScheduleRepository.save(schedule);
        return mapper.toScheduleSlot(saved);
    }

    @Transactional
    public void deleteSchedule(Integer scheduleId) {
        CourseSchedule schedule = courseScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("SCHEDULE_NOT_FOUND", "Schedule slot with id " + scheduleId + " was not found."));
        courseScheduleRepository.delete(schedule);
    }

    @Transactional
    public Map<String, Object> assignFaculty(AssignFacultyRequest request) {
        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("FACULTY_NOT_FOUND", "Faculty employee with id " + request.employeeId() + " was not found."));

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course with id " + request.courseId() + " was not found."));

        if (facultyCourseRepository.existsByEmployee_EmployeeIdAndCourse_CourseId(employee.getEmployeeId(), course.getCourseId())) {
            throw new ConflictException(
                    "ALREADY_ASSIGNED",
                    employee.getFullName() + " is already assigned to " + course.getCourseCode() + "."
            );
        }

        List<CourseSchedule> targetSlots = courseScheduleRepository.findByCourseIds(List.of(course.getCourseId()));
        List<Integer> currentCourseIds = facultyCourseRepository.findByEmployeeId(employee.getEmployeeId())
                .stream()
                .map(fc -> fc.getCourse().getCourseId())
                .toList();

        if (!targetSlots.isEmpty() && !currentCourseIds.isEmpty()) {
            List<CourseSchedule> existingSlots = courseScheduleRepository.findByCourseIds(currentCourseIds);
            for (CourseSchedule target : targetSlots) {
                for (CourseSchedule existing : existingSlots) {
                    if (TimeSlotUtils.overlaps(target.getDay(), target.getTime(), existing.getDay(), existing.getTime())) {
                        throw new ConflictException(
                                "FACULTY_TIME_CONFLICT",
                                employee.getFullName() + " has a schedule clash on " + target.getDay()
                                        + " between " + existing.getCourse().getCourseCode() + " (" + existing.getTime()
                                        + ") and " + course.getCourseCode() + " (" + target.getTime() + ")."
                        );
                    }
                }
            }
        }

        FacultyCourse fc = new FacultyCourse();
        fc.setEmployee(employee);
        fc.setCourse(course);
        FacultyCourse saved = facultyCourseRepository.save(fc);

        return Map.of(
                "assignmentId", saved.getId(),
                "employeeId", employee.getEmployeeId(),
                "facultyName", employee.getFullName(),
                "courseId", course.getCourseId(),
                "courseCode", course.getCourseCode()
        );
    }

    @Transactional
    public UserProfileResponse createUserAccount(CreateUserAccountRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (userAccountRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("EMAIL_ALREADY_EXISTS", "A user account already exists for " + normalizedEmail + ".");
        }

        Student linkedStudent = resolveLinkedStudent(request.role(), request.studentId(), null);

        UserAccount user = new UserAccount();
        user.setEmail(normalizedEmail);
        user.setFullName(request.fullName().trim());
        user.setRole(request.role());
        user.setActive(Boolean.TRUE);
        user.setStudent(linkedStudent);

        UserAccount saved = userAccountRepository.save(user);
        return mapper.toUserProfile(saved);
    }

    @Transactional
    public UserProfileResponse updateUserAccount(Integer userId, UpdateUserRoleRequest request, AuthenticatedUser actor) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User account with id " + userId + " was not found."));

        if (actor != null && actor.userId().equals(userId)) {
            if (!Boolean.TRUE.equals(request.active()) || request.role() != Role.ADMIN) {
                throw new BadRequestException(
                        "SELF_LOCKOUT_PREVENTED",
                        "Administrators cannot deactivate or demote their own currently active Admin account."
                );
            }
        }

        Student linkedStudent = resolveLinkedStudent(request.role(), request.studentId(), user);

        user.setRole(request.role());
        user.setActive(request.active());
        user.setStudent(linkedStudent);

        UserAccount saved = userAccountRepository.save(user);
        return mapper.toUserProfile(saved);
    }

    private Student resolveLinkedStudent(Role role, Integer requestedStudentId, UserAccount existingUser) {
        if (role == Role.STUDENT) {
            if (requestedStudentId == null) {
                throw new BadRequestException(
                        "STUDENT_ID_REQUIRED",
                        "studentId is required when provisioning or updating a STUDENT account."
                );
            }
            Student student = studentRepository.findByIdWithProfile(requestedStudentId)
                    .orElseThrow(() -> new ResourceNotFoundException("STUDENT_NOT_FOUND", "Student with id " + requestedStudentId + " was not found."));

            boolean alreadyOwnedByDifferentUser = existingUser == null
                    ? userAccountRepository.existsByStudent_StudentId(requestedStudentId)
                    : (existingUser.getStudent() == null || !existingUser.getStudent().getStudentId().equals(requestedStudentId))
                      && userAccountRepository.existsByStudent_StudentId(requestedStudentId);

            if (alreadyOwnedByDifferentUser) {
                throw new ConflictException(
                        "STUDENT_ALREADY_LINKED",
                        "Student " + student.getRollNumber() + " is already linked to another Google OAuth user account."
                );
            }
            return student;
        }

        if (requestedStudentId != null) {
            return studentRepository.findByIdWithProfile(requestedStudentId)
                    .orElseThrow(() -> new ResourceNotFoundException("STUDENT_NOT_FOUND", "Student with id " + requestedStudentId + " was not found."));
        }
        return null;
    }
}
