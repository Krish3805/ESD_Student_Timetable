package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Integer> {

    @Query("""
            SELECT cs FROM CourseSchedule cs
            JOIN FETCH cs.course c
            WHERE c.courseId IN :courseIds
            """)
    List<CourseSchedule> findByCourseIds(@Param("courseIds") Collection<Integer> courseIds);

    @Query("""
            SELECT cs FROM CourseSchedule cs
            JOIN FETCH cs.course c
            ORDER BY cs.day ASC, cs.time ASC, c.courseCode ASC
            """)
    List<CourseSchedule> findAllWithCourse();

    @Query("""
            SELECT cs FROM CourseSchedule cs
            JOIN FETCH cs.course c
            WHERE UPPER(cs.day) = UPPER(:day)
            """)
    List<CourseSchedule> findByDayIgnoreCaseWithCourse(@Param("day") String day);
}
