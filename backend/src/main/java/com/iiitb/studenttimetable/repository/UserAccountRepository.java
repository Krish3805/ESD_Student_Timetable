package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Integer> {

    @Query("SELECT u FROM UserAccount u LEFT JOIN FETCH u.student WHERE LOWER(u.email) = LOWER(:email)")
    Optional<UserAccount> findByEmailIgnoreCaseWithStudent(@Param("email") String email);

    @Query("SELECT u FROM UserAccount u LEFT JOIN FETCH u.student ORDER BY u.userId ASC")
    List<UserAccount> findAllWithStudent();

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByStudent_StudentId(Integer studentId);
}
