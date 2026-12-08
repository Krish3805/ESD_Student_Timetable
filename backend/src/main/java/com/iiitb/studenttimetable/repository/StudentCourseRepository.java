package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentCourseRepository extends JpaRepository<StudentCourse, Integer> {

    @Query("""
            SELECT sc FROM StudentCourse sc
            JOIN FETCH sc.course c
            WHERE sc.student.studentId = :studentId
            ORDER BY c.courseCode ASC
            """)
    List<StudentCourse> findByStudentIdWithCourse(@Param("studentId") Integer studentId);

    @Query("""
            SELECT sc FROM StudentCourse sc
            JOIN FETCH sc.student s
            JOIN FETCH s.domain
            LEFT JOIN FETCH s.specialisation
            JOIN FETCH sc.course c
            WHERE c.courseId = :courseId
            ORDER BY s.rollNumber ASC
            """)
    List<StudentCourse> findByCourseIdWithStudent(@Param("courseId") Integer courseId);

    @Query("""
            SELECT sc FROM StudentCourse sc
            JOIN FETCH sc.student s
            JOIN FETCH sc.course c
            ORDER BY s.rollNumber ASC, c.courseCode ASC
            """)
    List<StudentCourse> findAllWithDetails();

    Optional<StudentCourse> findByStudent_StudentIdAndCourse_CourseId(Integer studentId, Integer courseId);

    boolean existsByStudent_StudentIdAndCourse_CourseId(Integer studentId, Integer courseId);

    long countByCourse_CourseId(Integer courseId);
}
