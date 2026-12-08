package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    @Query("""
            SELECT s FROM Student s
            JOIN FETCH s.domain
            LEFT JOIN FETCH s.specialisation
            WHERE s.studentId = :studentId
            """)
    Optional<Student> findByIdWithProfile(@Param("studentId") Integer studentId);

    @Query("""
            SELECT s FROM Student s
            JOIN FETCH s.domain
            LEFT JOIN FETCH s.specialisation
            WHERE LOWER(s.email) = LOWER(:email)
            """)
    Optional<Student> findByEmailWithProfile(@Param("email") String email);

    @Query("""
            SELECT s FROM Student s
            JOIN FETCH s.domain
            LEFT JOIN FETCH s.specialisation
            ORDER BY s.rollNumber ASC
            """)
    List<Student> findAllWithProfiles();
}
