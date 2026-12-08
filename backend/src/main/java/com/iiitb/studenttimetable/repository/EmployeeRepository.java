package com.iiitb.studenttimetable.repository;

import com.iiitb.studenttimetable.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    @Query("SELECT e FROM Employee e JOIN FETCH e.department ORDER BY e.firstName, e.lastName")
    List<Employee> findAllWithDepartment();
}
