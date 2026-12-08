-- ============================================================================
-- ESD Mini Project - Problem Statement 1.4: Student TimeTable
-- File: alter_student_timetable.sql
-- Purpose: DDL script to add all Foreign Key relationships, composite UNIQUE
--          constraints, and query performance indexes after table creation.
-- ============================================================================

USE academic_erp_student;

-- Employees -> Departments
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department) REFERENCES departments (department_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT;

-- Students -> Domains & Specialisation
ALTER TABLE students
    ADD CONSTRAINT fk_students_domain
        FOREIGN KEY (domain) REFERENCES domains (domain_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    ADD CONSTRAINT fk_students_specialisation
        FOREIGN KEY (specialisation) REFERENCES specialisation (specialisation_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL;

-- User Accounts -> Students (nullable for Admin accounts)
ALTER TABLE user_accounts
    ADD CONSTRAINT fk_user_accounts_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL;

-- Faculty_Courses -> Employees & Courses
ALTER TABLE faculty_courses
    ADD CONSTRAINT fk_faculty_courses_employee
        FOREIGN KEY (faculty) REFERENCES employees (employee_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT fk_faculty_courses_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT uq_faculty_course
        UNIQUE (faculty, course_id);

-- Course_Schedule -> Courses
ALTER TABLE course_schedule
    ADD CONSTRAINT fk_course_schedule_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT uq_schedule_room_slot
        UNIQUE (day, time, room, building);

-- Specialisation_Course -> Specialisation & Courses
ALTER TABLE specialisation_course
    ADD CONSTRAINT fk_spec_course_specialisation
        FOREIGN KEY (specialisation_id) REFERENCES specialisation (specialisation_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT fk_spec_course_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT uq_spec_course
        UNIQUE (specialisation_id, course_id);

-- Course_Domain -> Courses & Domains
ALTER TABLE course_domain
    ADD CONSTRAINT fk_course_domain_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT fk_course_domain_domain
        FOREIGN KEY (domain_id) REFERENCES domains (domain_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT uq_course_domain
        UNIQUE (course_id, domain_id);

-- Student_Courses -> Students & Courses
ALTER TABLE student_courses
    ADD CONSTRAINT fk_student_courses_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT fk_student_courses_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT uq_student_course
        UNIQUE (student_id, course_id);

-- Performance indexes for timetable & course detail lookups
-- (students.email, students.roll_number, and student_courses.student_id are already indexed via UNIQUE constraints)
CREATE INDEX idx_user_accounts_role      ON user_accounts (role);
CREATE INDEX idx_course_schedule_course  ON course_schedule (course_id);
CREATE INDEX idx_faculty_courses_course  ON faculty_courses (course_id);
CREATE INDEX idx_spec_course_course      ON specialisation_course (course_id);
CREATE INDEX idx_course_domain_course    ON course_domain (course_id);
CREATE INDEX idx_student_courses_course  ON student_courses (course_id);
