package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Integer> {

    List<Course> findAllByOrderByCourseCodeAsc();
}
