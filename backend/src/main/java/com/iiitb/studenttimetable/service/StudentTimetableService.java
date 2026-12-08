package com.iiitb.studenttimetable.service;

import com.iiitb.studenttimetable.dto.*;
import com.iiitb.studenttimetable.entity.*;
import com.iiitb.studenttimetable.exception.ForbiddenAccessException;
import com.iiitb.studenttimetable.exception.ResourceNotFoundException;
import com.iiitb.studenttimetable.mapper.StudentTimetableMapper;
import com.iiitb.studenttimetable.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Core service implementing Problem Statement 1.4: Student TimeTable and Course Details aggregation.
 */
@Service
@Transactional(readOnly = true)
public class StudentTimetableService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final SpecialisationCourseRepository specialisationCourseRepository;
    private final CourseDomainRepository courseDomainRepository;
    private final StudentTimetableMapper mapper;

    public StudentTimetableService(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            StudentCourseRepository studentCourseRepository,
            FacultyCourseRepository facultyCourseRepository,
            CourseScheduleRepository courseScheduleRepository,
            SpecialisationCourseRepository specialisationCourseRepository,
            CourseDomainRepository courseDomainRepository,
            StudentTimetableMapper mapper
    ) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.facultyCourseRepository = facultyCourseRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.specialisationCourseRepository = specialisationCourseRepository;
        this.courseDomainRepository = courseDomainRepository;
        this.mapper = mapper;
    }

    public StudentTimetableResponse getStudentTimetable(Integer studentId) {
        Student student = studentRepository.findByIdWithProfile(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("STUDENT_NOT_FOUND", "Student with id " + studentId + " was not found."));

        List<StudentCourse> enrollments = studentCourseRepository.findByStudentIdWithCourse(studentId);
        if (enrollments.isEmpty()) {
            return new StudentTimetableResponse(
                    mapper.toStudentProfile(student),
                    0,
                    0,
                    0,
                    List.of(),
                    List.of(),
                    List.of()
            );
        }

        List<Integer> courseIds = enrollments.stream()
                .map(sc -> sc.getCourse().getCourseId())
                .distinct()
                .toList();

        CourseRelationIndex relations = loadCourseRelations(courseIds);

        List<StudentCourseDetailDto> selectedCourses = new ArrayList<>();
        List<StudentCourseDetailDto> unscheduledCourses = new ArrayList<>();
        List<StudentTimetableEntryDto> timetableEntries = new ArrayList<>();
        int totalEnrolledCredits = 0;

        for (StudentCourse enrollment : enrollments) {
            Course course = enrollment.getCourse();
            Integer cid = course.getCourseId();
            totalEnrolledCredits += course.getCredits();

            List<FacultySummaryDto> faculty = relations.facultyFor(course);
            List<SpecialisationSummaryDto> specs = relations.specialisationsFor(cid);
            List<DomainSummaryDto> domains = relations.domainsFor(cid);
            List<CourseSchedule> rawSlots = relations.rawSchedulesFor(cid);
            List<ScheduleSlotDto> slotDtos = rawSlots.stream()
                    .map(mapper::toScheduleSlot)
                    .toList();
            long enrolledCount = studentCourseRepository.countByCourse_CourseId(cid);

            StudentCourseDetailDto detail = mapper.toCourseDetail(
                    enrollment.getId(),
                    course,
                    enrolledCount,
                    enrollment.getComments(),
                    faculty,
                    specs,
                    domains,
                    slotDtos
            );
            selectedCourses.add(detail);

            if (rawSlots.isEmpty()) {
                unscheduledCourses.add(detail);
            } else {
                for (CourseSchedule slot : rawSlots) {
                    timetableEntries.add(mapper.toTimetableEntry(course, slot, faculty, specs));
                }
            }
        }

        timetableEntries.sort(Comparator
                .comparingInt((StudentTimetableEntryDto e) -> TimeSlotUtils.dayOrder(e.day()))
                .thenComparingInt(e -> TimeSlotUtils.startMinutes(e.time()))
                .thenComparing(StudentTimetableEntryDto::courseCode));

        return new StudentTimetableResponse(
                mapper.toStudentProfile(student),
                selectedCourses.size(),
                totalEnrolledCredits,
                timetableEntries.size(),
                selectedCourses,
                timetableEntries,
                unscheduledCourses
        );
    }

    public StudentCourseDetailDto getCourseDetailForStudent(Integer studentId, Integer courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course with id " + courseId + " was not found."));

        StudentCourse enrollment = studentCourseRepository
                .findByStudent_StudentIdAndCourse_CourseId(studentId, courseId)
                .orElseThrow(() -> new ForbiddenAccessException(
                        "COURSE_ACCESS_DENIED",
                        "You are not enrolled in course " + course.getCourseCode() + ". Students can only view details for their selected courses."
                ));

        return buildSingleCourseDetail(enrollment.getId(), course, enrollment.getComments());
    }

    public StudentCourseDetailDto getCourseDetailAsAdmin(Integer courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course with id " + courseId + " was not found."));
        return buildSingleCourseDetail(null, course, null);
    }

    CourseRelationIndex loadCourseRelations(Collection<Integer> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            return CourseRelationIndex.empty();
        }
        Map<Integer, List<FacultySummaryDto>> facultyByCourse = new HashMap<>();
        for (FacultyCourse fc : facultyCourseRepository.findAllByCourseIds(courseIds)) {
            facultyByCourse.computeIfAbsent(fc.getCourse().getCourseId(), k -> new ArrayList<>())
                    .add(mapper.toFacultySummary(fc.getEmployee()));
        }

        Map<Integer, List<SpecialisationSummaryDto>> specsByCourse = new HashMap<>();
        for (SpecialisationCourse sc : specialisationCourseRepository.findByCourseIds(courseIds)) {
            specsByCourse.computeIfAbsent(sc.getCourse().getCourseId(), k -> new ArrayList<>())
                    .add(mapper.toSpecialisationSummary(sc.getSpecialisation()));
        }

        Map<Integer, List<DomainSummaryDto>> domainsByCourse = new HashMap<>();
        for (CourseDomain cd : courseDomainRepository.findByCourseIds(courseIds)) {
            domainsByCourse.computeIfAbsent(cd.getCourse().getCourseId(), k -> new ArrayList<>())
                    .add(mapper.toDomainSummary(cd.getDomain()));
        }

        Map<Integer, List<CourseSchedule>> schedulesByCourse = new HashMap<>();
        for (CourseSchedule slot : courseScheduleRepository.findByCourseIds(courseIds)) {
            schedulesByCourse.computeIfAbsent(slot.getCourse().getCourseId(), k -> new ArrayList<>())
                    .add(slot);
        }
        schedulesByCourse.values().forEach(list -> list.sort(Comparator
                .comparingInt((CourseSchedule cs) -> TimeSlotUtils.dayOrder(cs.getDay()))
                .thenComparingInt(cs -> TimeSlotUtils.startMinutes(cs.getTime()))));

        return new CourseRelationIndex(facultyByCourse, specsByCourse, domainsByCourse, schedulesByCourse);
    }

    private StudentCourseDetailDto buildSingleCourseDetail(Integer enrollmentId, Course course, String comments) {
        Integer cid = course.getCourseId();
        CourseRelationIndex relations = loadCourseRelations(List.of(cid));
        long enrolledCount = studentCourseRepository.countByCourse_CourseId(cid);
        List<ScheduleSlotDto> slots = relations.rawSchedulesFor(cid).stream()
                .map(mapper::toScheduleSlot)
                .toList();
        return mapper.toCourseDetail(
                enrollmentId,
                course,
                enrolledCount,
                comments,
                relations.facultyFor(course),
                relations.specialisationsFor(cid),
                relations.domainsFor(cid),
                slots
        );
    }

    record CourseRelationIndex(
            Map<Integer, List<FacultySummaryDto>> facultyByCourse,
            Map<Integer, List<SpecialisationSummaryDto>> specsByCourse,
            Map<Integer, List<DomainSummaryDto>> domainsByCourse,
            Map<Integer, List<CourseSchedule>> schedulesByCourse
    ) {
        static CourseRelationIndex empty() {
            return new CourseRelationIndex(Map.of(), Map.of(), Map.of(), Map.of());
        }

        List<FacultySummaryDto> facultyFor(Course course) {
            List<FacultySummaryDto> mapped = facultyByCourse.getOrDefault(course.getCourseId(), List.of());
            if (!mapped.isEmpty()) {
                return mapped;
            }
            if (course.getFaculty() != null && !course.getFaculty().isBlank()) {
                return List.of(new FacultySummaryDto(null, course.getFaculty(), "Course Instructor", "N/A", "Academic Faculty"));
            }
            return List.of();
        }

        List<SpecialisationSummaryDto> specialisationsFor(Integer courseId) {
            return specsByCourse.getOrDefault(courseId, List.of());
        }

        List<DomainSummaryDto> domainsFor(Integer courseId) {
            return domainsByCourse.getOrDefault(courseId, List.of());
        }

        List<CourseSchedule> rawSchedulesFor(Integer courseId) {
            return schedulesByCourse.getOrDefault(courseId, List.of());
        }
    }
}
