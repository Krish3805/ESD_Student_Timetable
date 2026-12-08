package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.Domain;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DomainRepository extends JpaRepository<Domain, Integer> {
}
