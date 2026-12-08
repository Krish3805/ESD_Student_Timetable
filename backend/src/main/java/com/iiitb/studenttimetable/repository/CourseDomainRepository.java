package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.CourseDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CourseDomainRepository extends JpaRepository<CourseDomain, Integer> {

    @Query("""
            SELECT cd FROM CourseDomain cd
            JOIN FETCH cd.domain d
            JOIN FETCH cd.course c
            WHERE c.courseId IN :courseIds
            ORDER BY d.program ASC, d.batch ASC
            """)
    List<CourseDomain> findByCourseIds(@Param("courseIds") Collection<Integer> courseIds);

    @Query("""
            SELECT cd FROM CourseDomain cd
            JOIN FETCH cd.domain d
            JOIN FETCH cd.course c
            ORDER BY c.courseCode ASC, d.program ASC
            """)
    List<CourseDomain> findAllWithDetails();
}
