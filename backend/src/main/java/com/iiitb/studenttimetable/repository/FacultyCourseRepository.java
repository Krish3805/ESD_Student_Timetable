package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.FacultyCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface FacultyCourseRepository extends JpaRepository<FacultyCourse, Integer> {

    @Query("""
            SELECT fc FROM FacultyCourse fc
            JOIN FETCH fc.employee e
            JOIN FETCH e.department
            JOIN FETCH fc.course c
            WHERE c.courseId IN :courseIds
            ORDER BY c.courseCode ASC, e.firstName ASC
            """)
    List<FacultyCourse> findAllByCourseIds(@Param("courseIds") Collection<Integer> courseIds);

    @Query("""
            SELECT fc FROM FacultyCourse fc
            JOIN FETCH fc.employee e
            JOIN FETCH e.department
            JOIN FETCH fc.course c
            ORDER BY c.courseCode ASC, e.firstName ASC
            """)
    List<FacultyCourse> findAllWithDetails();

    @Query("""
            SELECT fc FROM FacultyCourse fc
            JOIN FETCH fc.employee e
            JOIN FETCH fc.course c
            WHERE e.employeeId = :employeeId
            """)
    List<FacultyCourse> findByEmployeeId(@Param("employeeId") Integer employeeId);

    boolean existsByEmployee_EmployeeIdAndCourse_CourseId(Integer employeeId, Integer courseId);
}
