-- ============================================================================
-- ESD Mini Project - Problem Statement 1.4: Student TimeTable
-- File: insert_student_timetable.sql
-- Purpose: Realistic Academic ERP seed data covering:
--          - Separate Google OAuth Admin (vaghasiyakrish63@gmail.com) & Normal User
--            Student (kirshades@gmail.com) accounts
--          - Multiple students, faculty, courses, specializations, domains, and
--            weekly room/building timetable slots
--          - Edge cases:
--            * Course with 0 scheduled slots (CS799 Independent Study)
--            * Multi-faculty & multi-specialization course (CS602)
--            * Student with 0 selected courses (Riya Verma, MT2026099)
--            * Course at full capacity (CS705, capacity = 2, 2 enrolled)
--            * Course conflicting with Krish's AI501 slot (CS690, Tue 09:30-11:00)
--            * Disabled Google OAuth account (inactive.student@iiitb.ac.in)
-- ============================================================================

USE academic_erp_student;

-- 1. Departments
INSERT INTO departments (department_id, name, capacity) VALUES
(1, 'Computer Science & Engineering', 45),
(2, 'Data Science & Artificial Intelligence', 35),
(3, 'Networking & Communication Systems', 30);

-- 2. Employees (Faculty Members)
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, department) VALUES
(1, 'Ananya',    'Rao',    'ananya.rao@iiitb.ac.in',    'Professor',           NULL, 1),
(2, 'Vikram',    'Mehta',  'vikram.mehta@iiitb.ac.in',  'Associate Professor', NULL, 1),
(3, 'Meera',     'Iyer',   'meera.iyer@iiitb.ac.in',    'Associate Professor', NULL, 2),
(4, 'Siddharth', 'Nair',   'siddharth.nair@iiitb.ac.in','Assistant Professor', NULL, 3);

-- 3. Domains (Academic Programs & Batches)
INSERT INTO domains (domain_id, program, batch, capacity, qualification) VALUES
(1, 'M.Tech CSE',  '2025', 120, 'B.Tech / B.E.'),
(2, 'M.Tech CSE',  '2026', 140, 'B.Tech / B.E.'),
(3, 'iM.Tech CSE', '2026', 90,  '10+2'),
(4, 'M.Tech ECE',  '2026', 75,  'B.Tech / B.E.');

-- 4. Specialisation
INSERT INTO specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
(1, 'TS-CS', 'Theory & Systems for Computing', 'Core systems engineering, algorithms, distributed systems, and enterprise architecture.', 2026, 20),
(2, 'AI-DS', 'Artificial Intelligence & Data Science', 'Statistical modeling, deep learning, machine intelligence, and scalable data pipelines.', 2026, 20),
(3, 'NC',    'Networking & Communication', 'Cloud networking, software-defined protocols, and fault-tolerant communication systems.', 2026, 20),
(4, 'VLSI',  'VLSI & Embedded Systems', 'SoC design, hardware verification, and embedded architectures.', 2026, 20);

-- 5. Courses
INSERT INTO courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
(1, 'CS513', 'Enterprise Software Development', 'Full-stack enterprise architecture, REST APIs, ORM, OAuth2 RBAC, and React frontends.', 2026, 'Term 1', 'Prof. Ananya Rao', 4, 60),
(2, 'CS511', 'Algorithms & Data Structures', 'Asymptotic analysis, graph algorithms, dynamic programming, and randomized algorithms.', 2026, 'Term 1', 'Prof. Vikram Mehta', 4, 80),
(3, 'CS602', 'Distributed Cloud Systems', 'Consensus protocols, replication, fault tolerance, and cloud-native microservices.', 2026, 'Term 1', 'Prof. Ananya Rao, Prof. Siddharth Nair', 4, 45),
(4, 'AI501', 'Machine Learning', 'Supervised and unsupervised learning, convex optimization, and deep neural foundations.', 2026, 'Term 1', 'Prof. Meera Iyer', 4, 70),
(5, 'CS799', 'Independent Research Seminar', 'Faculty-mentored research seminar with flexible advisory meetings (0 fixed timetable slots demo).', 2026, 'Term 1', 'Prof. Vikram Mehta', 2, 20),
(6, 'CS520', 'Database Management Systems', 'Relational algebra, indexing, query optimization, transactions, and recovery.', 2026, 'Term 1', 'Prof. Siddharth Nair', 4, 65),
(7, 'NC510', 'Advanced Computer Networks', 'Software-defined networking, congestion control, and high-speed packet switching.', 2026, 'Term 1', 'Prof. Vikram Mehta', 4, 45),
(8, 'CS690', 'Cloud Security Engineering', 'Zero-trust architecture, applied cryptography, and container runtime security.', 2026, 'Term 1', 'Prof. Siddharth Nair', 4, 35),
(9, 'CS705', 'Systems Capstone Lab', 'Small-cohort intensive capstone workshop (seeded at full 2/2 capacity for exception demo).', 2026, 'Term 1', 'Prof. Ananya Rao', 2, 2);

-- 6. Students
INSERT INTO students (student_id, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain, specialisation) VALUES
(1, 'MT2026044',  'Krish',   'Vaghasiya', 'kirshades@gmail.com', NULL, 3.91, 18, 2028, 2, 1),
(2, 'MT2026001',  'Aarav',   'Sharma',    'aarav.sharma@iiitb.ac.in',   NULL, 3.84, 14, 2028, 2, 2),
(3, 'MT2026002',  'Diya',    'Nair',      'diya.nair@iiitb.ac.in',      NULL, 3.93, 14, 2028, 2, 1),
(4, 'MT2026003',  'Rohan',   'Kulkarni',  'rohan.kulkarni@iiitb.ac.in', NULL, 3.72, 12, 2028, 2, 3),
(5, 'IMT2026011', 'Karan',   'Malhotra',  'karan.malhotra@iiitb.ac.in', NULL, 3.80, 64, 2030, 3, 2),
(6, 'MT2026099',  'Riya',    'Verma',     'riya.verma@iiitb.ac.in',     NULL, 3.65, 0,  2028, 2, NULL),
(7, 'MT2026077',  'Sneha',   'Deshmukh',  'inactive.student@iiitb.ac.in', NULL, 3.76, 12, 2028, 2, 2);

-- 7. User Accounts (Google OAuth RBAC)
INSERT INTO user_accounts (user_id, email, full_name, role, is_active, student_id) VALUES
(1, 'vaghasiyakrish63@gmail.com',   'Krish Admin',           'ADMIN',   TRUE,  NULL),
(2, 'kirshades@gmail.com',          'Krish Vaghasiya',       'STUDENT', TRUE,  1),
(3, 'aarav.sharma@iiitb.ac.in',     'Aarav Sharma',          'STUDENT', TRUE,  2),
(4, 'diya.nair@iiitb.ac.in',        'Diya Nair',             'STUDENT', TRUE,  3),
(5, 'riya.verma@iiitb.ac.in',       'Riya Verma',            'STUDENT', TRUE,  6),
(6, 'inactive.student@iiitb.ac.in', 'Sneha Deshmukh (Disabled)', 'STUDENT', FALSE, 7);

-- 8. Faculty_Courses (Employees <-> Courses)
INSERT INTO faculty_courses (id, faculty, course_id) VALUES
(1,  1, 1), -- CS513 -> Prof. Ananya Rao
(2,  2, 2), -- CS511 -> Prof. Vikram Mehta
(3,  1, 3), -- CS602 -> Prof. Ananya Rao (co-taught)
(4,  4, 3), -- CS602 -> Prof. Siddharth Nair (co-taught)
(5,  3, 4), -- AI501 -> Prof. Meera Iyer
(6,  2, 5), -- CS799 -> Prof. Vikram Mehta
(7,  4, 6), -- CS520 -> Prof. Siddharth Nair
(8,  2, 7), -- NC510 -> Prof. Vikram Mehta
(9,  4, 8), -- CS690 -> Prof. Siddharth Nair
(10, 1, 9); -- CS705 -> Prof. Ananya Rao

-- 9. Course_Schedule (Timetable Slots & Rooms)
-- Note: CS799 intentionally has 0 scheduled slots (Unscheduled Seminar edge case)
INSERT INTO course_schedule (id, course_id, time, day, room, building) VALUES
(1,  1, '09:30 - 11:00', 'MONDAY',    'C-101', 'Ramanujan Block'),
(2,  1, '09:30 - 11:00', 'WEDNESDAY', 'C-101', 'Ramanujan Block'),
(3,  2, '11:15 - 12:45', 'TUESDAY',   'A-204', 'Aryabhata Block'),
(4,  2, '11:15 - 12:45', 'THURSDAY',  'A-204', 'Aryabhata Block'),
(5,  3, '14:00 - 15:30', 'FRIDAY',    'L-302', 'Innovation Lab'),
(6,  4, '09:30 - 11:00', 'TUESDAY',   'R-201', 'Ramanujan Block'),
(7,  4, '09:30 - 11:00', 'THURSDAY',  'R-201', 'Ramanujan Block'),
(8,  6, '14:00 - 15:30', 'MONDAY',    'A-102', 'Aryabhata Block'),
(9,  7, '15:45 - 17:15', 'WEDNESDAY', 'N-203', 'Innovation Lab'),
(10, 8, '09:30 - 11:00', 'TUESDAY',   'L-105', 'Innovation Lab'),
(11, 9, '10:00 - 11:30', 'SATURDAY',  'S-105', 'Ramanujan Block');

-- 10. Specialisation_Course (Specialisations <-> Courses)
INSERT INTO specialisation_course (id, specialisation_id, course_id) VALUES
(1,  1, 1), -- CS513 -> TS-CS
(2,  2, 1), -- CS513 -> AI-DS
(3,  1, 2), -- CS511 -> TS-CS
(4,  1, 3), -- CS602 -> TS-CS (multi-specialization)
(5,  3, 3), -- CS602 -> NC    (multi-specialization)
(6,  2, 4), -- AI501 -> AI-DS
(7,  1, 5), -- CS799 -> TS-CS
(8,  1, 6), -- CS520 -> TS-CS
(9,  2, 6), -- CS520 -> AI-DS
(10, 3, 7), -- NC510 -> NC
(11, 3, 8), -- CS690 -> NC
(12, 1, 9); -- CS705 -> TS-CS

-- 11. Course_Domain (Eligible Domains <-> Courses)
INSERT INTO course_domain (id, course_id, domain_id) VALUES
(1,  1, 1), (2,  1, 2), (3,  1, 3),
(4,  2, 2), (5,  2, 3),
(6,  3, 1), (7,  3, 2),
(8,  4, 2), (9,  4, 3),
(10, 5, 2),
(11, 6, 2), (12, 6, 3),
(13, 7, 2), (14, 7, 4),
(15, 8, 2),
(16, 9, 2);

-- 12. Student_Courses (Selected Courses per Student)
-- Student 1 (Krish Vaghasiya - kirshades@gmail.com): 5 selected courses (zero time clash)
INSERT INTO student_courses (student_id, course_id, comments) VALUES
(1, 1, 'Core TS-CS systems engineering'),
(1, 2, 'Foundational core requirement'),
(1, 3, 'Distributed systems track elective'),
(1, 4, 'AI-DS breadth elective'),
(1, 5, 'Faculty-guided independent seminar'),

-- Student 2 (Aarav Sharma): 4 courses (includes CS705)
(2, 1, 'AI-DS cross-listed core'),
(2, 4, 'AI-DS primary core'),
(2, 6, 'Data engineering elective'),
(2, 9, 'Capstone cohort seat 1/2'),

-- Student 3 (Diya Nair): 4 courses (includes CS705, filling 2/2 capacity)
(3, 1, 'TS-CS core'),
(3, 2, 'Core algorithms'),
(3, 3, 'Cloud systems elective'),
(3, 9, 'Capstone cohort seat 2/2'),

-- Student 4 (Rohan Kulkarni): 3 courses
(4, 3, 'Networking & Cloud core'),
(4, 7, 'NC primary core'),
(4, 8, 'Security elective'),

-- Student 5 (Karan Malhotra): 3 courses
(5, 1, 'iM.Tech systems elective'),
(5, 4, 'iM.Tech AI track'),
(5, 6, 'iM.Tech database core');

-- Student 6 (Riya Verma, MT2026099) intentionally has 0 selected courses!
