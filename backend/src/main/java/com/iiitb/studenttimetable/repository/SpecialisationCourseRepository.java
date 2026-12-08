package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.SpecialisationCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SpecialisationCourseRepository extends JpaRepository<SpecialisationCourse, Integer> {

    @Query("""
            SELECT sc FROM SpecialisationCourse sc
            JOIN FETCH sc.specialisation sp
            JOIN FETCH sc.course c
            WHERE c.courseId IN :courseIds
            ORDER BY sp.code ASC
            """)
    List<SpecialisationCourse> findByCourseIds(@Param("courseIds") Collection<Integer> courseIds);

    @Query("""
            SELECT sc FROM SpecialisationCourse sc
            JOIN FETCH sc.specialisation sp
            JOIN FETCH sc.course c
            ORDER BY c.courseCode ASC, sp.code ASC
            """)
    List<SpecialisationCourse> findAllWithDetails();
}
