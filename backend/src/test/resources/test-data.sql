INSERT INTO departments (name, capacity) VALUES
('Computer Science & Engineering', 45),
('Data Science & Artificial Intelligence', 35);

INSERT INTO employees (first_name, last_name, email, title, photograph_path, department) VALUES
('Ananya', 'Rao', 'ananya.rao@iiitb.ac.in', 'Professor', NULL, 1),
('Vikram', 'Mehta', 'vikram.mehta@iiitb.ac.in', 'Associate Professor', NULL, 1),
('Meera', 'Iyer', 'meera.iyer@iiitb.ac.in', 'Associate Professor', NULL, 2);

INSERT INTO domains (program, batch, capacity, qualification) VALUES
('M.Tech CSE', '2026', 140, 'B.Tech / B.E.');

INSERT INTO specialisation (code, name, description, year, credits_required) VALUES
('TS-CS', 'Theory & Systems for Computing', 'Systems & Architecture', 2026, 20),
('AI-DS', 'Artificial Intelligence & Data Science', 'AI & ML', 2026, 20),
('NC', 'Networking & Communication', 'Networks', 2026, 20);

-- Course IDs: 1=CS513, 2=CS511, 3=CS602, 4=CS799 (unscheduled), 5=CS520 (free), 6=CS690 (clashes CS513), 7=CS705 (full cap=1)
INSERT INTO courses (course_code, name, description, year, term, faculty, credits, capacity) VALUES
('CS513', 'Enterprise Software Development', 'Full-stack enterprise architecture.', 2026, 'Term 1', 'Prof. Ananya Rao', 4, 60),
('CS511', 'Algorithms & Data Structures', 'Graph and dynamic algorithms.', 2026, 'Term 1', 'Prof. Vikram Mehta', 4, 80),
('CS602', 'Distributed Cloud Systems', 'Consensus and microservices.', 2026, 'Term 1', 'Prof. Ananya Rao, Prof. Meera Iyer', 4, 45),
('CS799', 'Independent Research Seminar', 'Unscheduled seminar course.', 2026, 'Term 1', 'Prof. Vikram Mehta', 2, 20),
('CS520', 'Database Management Systems', 'Relational systems.', 2026, 'Term 1', 'Prof. Meera Iyer', 4, 65),
('CS690', 'Cloud Security Engineering', 'Overlaps CS513 Mon 09:30-11:00.', 2026, 'Term 1', 'Prof. Meera Iyer', 4, 35),
('CS705', 'Systems Capstone Lab', 'Full capacity demo course.', 2026, 'Term 1', 'Prof. Ananya Rao', 2, 1);

-- Students: 1=Krish, 2=Aarav, 3=Riya (0 courses), 4=Sneha (disabled account)
INSERT INTO students (roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain, specialisation) VALUES
('MT2026044', 'Krish', 'Vaghasiya', 'kirshades@gmail.com', NULL, 3.91, 14, 2028, 1, 1),
('MT2026001', 'Aarav', 'Sharma', 'aarav.sharma@iiitb.ac.in', NULL, 3.84, 10, 2028, 1, 2),
('MT2026099', 'Riya', 'Verma', 'riya.verma@iiitb.ac.in', NULL, 3.65, 0, 2028, 1, NULL),
('MT2026077', 'Sneha', 'Deshmukh', 'inactive.student@iiitb.ac.in', NULL, 3.76, 12, 2028, 1, 2);

-- Users: 1=Krish Admin, 2=Krish Student, 3=Riya Student, 4=Disabled Student
INSERT INTO user_accounts (email, full_name, role, is_active, student_id, created_at) VALUES
('vaghasiyakrish63@gmail.com', 'Krish Admin', 'ADMIN', TRUE, NULL, CURRENT_TIMESTAMP),
('kirshades@gmail.com', 'Krish Vaghasiya', 'STUDENT', TRUE, 1, CURRENT_TIMESTAMP),
('riya.verma@iiitb.ac.in', 'Riya Verma', 'STUDENT', TRUE, 3, CURRENT_TIMESTAMP),
('inactive.student@iiitb.ac.in', 'Inactive Student', 'STUDENT', FALSE, 4, CURRENT_TIMESTAMP);

INSERT INTO faculty_courses (faculty, course_id) VALUES
(1, 1),
(2, 2),
(1, 3),
(3, 3),
(2, 4),
(3, 5),
(3, 6),
(1, 7);

INSERT INTO course_schedule (course_id, time, day, room, building) VALUES
(1, '09:30 - 11:00', 'MONDAY', 'C-101', 'Ramanujan Block'),
(1, '09:30 - 11:00', 'WEDNESDAY', 'C-101', 'Ramanujan Block'),
(2, '11:15 - 12:45', 'TUESDAY', 'A-204', 'Aryabhata Block'),
(3, '14:00 - 15:30', 'FRIDAY', 'L-302', 'Innovation Lab'),
(5, '14:00 - 15:30', 'MONDAY', 'A-102', 'Aryabhata Block'),
(6, '09:30 - 11:00', 'MONDAY', 'L-105', 'Innovation Lab'),
(7, '10:00 - 11:30', 'SATURDAY', 'S-105', 'Ramanujan Block');

INSERT INTO specialisation_course (specialisation_id, course_id) VALUES
(1, 1),
(2, 1),
(1, 2),
(1, 3),
(3, 3),
(1, 4),
(1, 5),
(3, 6),
(1, 7);

INSERT INTO course_domain (course_id, domain_id) VALUES
(1, 1), (2, 1), (3, 1), (4, 1), (5, 1), (6, 1), (7, 1);

-- Krish selected courses: CS513 (1), CS511 (2), CS602 (3), CS799 (4 - unscheduled)
-- Aarav selected courses: CS705 (7 - fills capacity 1/1)
INSERT INTO student_courses (student_id, course_id, comments) VALUES
(1, 1, 'Core TS-CS systems'),
(1, 2, 'Foundational core'),
(1, 3, 'Distributed systems elective'),
(1, 4, 'Independent seminar'),
(2, 7, 'Full capacity seat 1/1');
