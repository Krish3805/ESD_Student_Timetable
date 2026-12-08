package com.iiitb.studenttimetable.mapper;

import com.iiitb.studenttimetable.dto.*;
import com.iiitb.studenttimetable.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Maps JPA entities into API DTO records without exposing internal persistence structures.
 */
@Component
public class StudentTimetableMapper {

    public UserProfileResponse toUserProfile(UserAccount user) {
        Student student = user.getStudent();
        String domainLabel = student != null && student.getDomain() != null
                ? student.getDomain().getProgram() + " (" + student.getDomain().getBatch() + ")"
                : null;
        String specCode = student != null && student.getSpecialisation() != null
                ? student.getSpecialisation().getCode() + " - " + student.getSpecialisation().getName()
                : null;
        return new UserProfileResponse(
                user.getUserId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isActive(),
                student != null ? student.getStudentId() : null,
                student != null ? student.getRollNumber() : null,
                domainLabel,
                specCode
        );
    }

    public StudentProfileSummaryDto toStudentProfile(Student student) {
        Specialisation spec = student.getSpecialisation();
        Domain domain = student.getDomain();
        return new StudentProfileSummaryDto(
                student.getStudentId(),
                student.getRollNumber(),
                student.getFullName(),
                student.getEmail(),
                student.getCgpa(),
                student.getTotalCredits(),
                student.getGraduationYear(),
                domain.getProgram(),
                domain.getBatch(),
                domain.getQualification(),
                spec != null ? spec.getCode() : null,
                spec != null ? spec.getName() : null
        );
    }

    public FacultySummaryDto toFacultySummary(Employee employee) {
        return new FacultySummaryDto(
                employee.getEmployeeId(),
                employee.getFullName(),
                employee.getTitle(),
                employee.getEmail(),
                employee.getDepartment().getName()
        );
    }

    public SpecialisationSummaryDto toSpecialisationSummary(Specialisation spec) {
        return new SpecialisationSummaryDto(
                spec.getSpecialisationId(),
                spec.getCode(),
                spec.getName(),
                spec.getDescription(),
                spec.getYear(),
                spec.getCreditsRequired()
        );
    }

    public DomainSummaryDto toDomainSummary(Domain domain) {
        return new DomainSummaryDto(
                domain.getDomainId(),
                domain.getProgram(),
                domain.getBatch(),
                domain.getQualification()
        );
    }

    public ScheduleSlotDto toScheduleSlot(CourseSchedule schedule) {
        return new ScheduleSlotDto(
                schedule.getId(),
                schedule.getDay(),
                schedule.getTime(),
                schedule.getRoom(),
                schedule.getBuilding()
        );
    }

    public StudentCourseDetailDto toCourseDetail(
            Integer enrollmentId,
            Course course,
            long enrolledCount,
            String enrollmentComments,
            List<FacultySummaryDto> facultyMembers,
            List<SpecialisationSummaryDto> specialisations,
            List<DomainSummaryDto> eligibleDomains,
            List<ScheduleSlotDto> scheduleSlots
    ) {
        return new StudentCourseDetailDto(
                enrollmentId,
                course.getCourseId(),
                course.getCourseCode(),
                course.getName(),
                course.getDescription(),
                course.getYear(),
                course.getTerm(),
                course.getCredits(),
                course.getCapacity(),
                enrolledCount,
                enrollmentComments,
                facultyMembers,
                specialisations,
                eligibleDomains,
                scheduleSlots
        );
    }

    public StudentTimetableEntryDto toTimetableEntry(
            Course course,
            CourseSchedule slot,
            List<FacultySummaryDto> facultyMembers,
            List<SpecialisationSummaryDto> specialisations
    ) {
        List<String> facultyNames = facultyMembers.stream()
                .map(f -> f.title() + " " + f.fullName())
                .toList();
        return new StudentTimetableEntryDto(
                slot.getId(),
                course.getCourseId(),
                course.getCourseCode(),
                course.getName(),
                slot.getDay(),
                slot.getTime(),
                slot.getRoom(),
                slot.getBuilding(),
                course.getCredits(),
                course.getYear(),
                course.getTerm(),
                facultyNames,
                specialisations
        );
    }

    public AdminEnrollmentSummaryDto toAdminEnrollment(StudentCourse sc) {
        return new AdminEnrollmentSummaryDto(
                sc.getId(),
                sc.getStudent().getStudentId(),
                sc.getStudent().getRollNumber(),
                sc.getStudent().getFullName(),
                sc.getCourse().getCourseId(),
                sc.getCourse().getCourseCode(),
                sc.getCourse().getName(),
                sc.getComments()
        );
    }
}
