# Project Engineering Notes — 1.4 Student TimeTable

Detailed architectural notes covering everything implemented in this project and the rationale behind key decisions.

---

## 1. Scope Discipline (Why These 12 Entities?)
From the full `Academic-ERP` UML schema (`ESD_Project_UML.jpg`), Problem Statement **1.4 Student TimeTable** requires:
- Knowing who the logged-in **Student** is and their academic context (`students`, `domains`, `specialisation`).
- Knowing which courses the student selected (`student_courses`, `courses`, `course_domain`).
- Displaying weekly class timings and room/building numbers (`course_schedule`).
- Displaying assigned faculty details (`faculty_courses`, `employees`, `departments`).
- Displaying course specializations (`specialisation_course`, `specialisation`).
- Enforcing Google OAuth2 + RBAC (`user_accounts` with `ADMIN` & `STUDENT`).

Unrelated ERP domains (`Placement`, `Hostel`, `Bills`, `Student_Bills`, `Student_Payment`, `Employee_Salary`, `Alumni`, `Organisations`, `Grades`, `Course_TA`, `Swap_Application`) are intentionally omitted in accordance with Deliverable #2a.

---

## 2. Database Design & Isolation
1. **Isolated Schema (`academic_erp_student`)**: Uses a dedicated database name so it coexists safely alongside any other Academic ERP database on the same MySQL 8.0 server.
2. **Three-Script Convention**:
   - `create_student_timetable.sql`: Clean idempotent table creation (`DROP` child-first, `CREATE` parent-first), PKs, `NOT NULL`, single-column `UNIQUE`, and `CHECK` constraints (`role`, `day`, `cgpa`, `credits`, `capacity`, `year`).
   - `alter_student_timetable.sql`: All `FOREIGN KEY` constraints (`ON UPDATE CASCADE` with deliberate `RESTRICT` / `CASCADE` / `SET NULL`), composite `UNIQUE` keys (`uq_faculty_course`, `uq_schedule_room_slot`, `uq_spec_course`, `uq_course_domain`, `uq_student_course`), and 6 query indexes (avoiding duplicates already covered by `UNIQUE` constraints).
   - `insert_student_timetable.sql`: Seed data using `vaghasiyakrish63@gmail.com` (`ADMIN`) and `kirshades@gmail.com` (`STUDENT` -> `MT2026044`), plus deliberate edge-case fixtures (`CS799` unscheduled course, `CS602` multi-faculty & multi-specialisation, `Riya Verma` with 0 selected courses, `CS705` at full capacity, `CS690` overlapping Krish's `AI501` slot, and an inactive user account).

---

## 3. Backend Layering & Correctness Highlights
1. **Hibernate 6 + MySQL 8 Validation**:
   - `UserAccount.role` uses `@Enumerated(EnumType.STRING)` + `@JdbcTypeCode(SqlTypes.VARCHAR)` so `spring.jpa.hibernate.ddl-auto=validate` validates cleanly against MySQL `VARCHAR(20)` + `CHECK (role IN ('ADMIN','STUDENT'))`.
   - `application.properties` supports both MySQL 8.0 (`jdbc:mysql://...`) and MariaDB (`jdbc:mariadb://...`), auto-detects the JDBC dialect/driver, and imports `.env` natively via `spring.config.import`. `application-test.properties` sets `NON_KEYWORDS=DAY,YEAR` for H2 2.3 compatibility with the `day` and `year` column names from `ESD_Project_UML.jpg`.
2. **Zero N+1 Queries**:
   - `StudentTimetableService.loadCourseRelations(courseIds)` fetches faculty, specializations, eligible domains, and weekly schedules in 4 batched `JOIN FETCH` queries instead of querying per course.
3. **Faculty Display Fallback**:
   - `CourseRelationIndex.facultyFor(Course)` prefers normalized `faculty_courses -> employees -> departments`, and gracefully falls back to `courses.faculty` if an admin has not yet linked an `Employee` row.
4. **Triple Timetable Conflict Protection (`AdminManagementService` + `TimeSlotUtils`)**:
   - Adding a schedule slot checks **room/building overlap**, **faculty teaching overlap**, and **enrolled student overlap**.
   - Enrolling a student checks **duplicate enrollment**, **domain eligibility**, **course capacity**, and **student timetable overlap** against their already selected courses.
5. **Security & Horizontal Authorization**:
   - `CustomAuthorizationRequestResolver` appends `prompt=select_account` so Google always displays the account chooser when switching between `vaghasiyakrish63@gmail.com` and `kirshades@gmail.com`.
   - Email lookup is case-insensitive (`LOWER(u.email) = LOWER(:email)`), handling `Vaghasiyakrish63@gmail.com` vs `vaghasiyakrish63@gmail.com` transparently.
   - `JwtAuthenticationFilter` re-queries `UserAccount` on every API request so role updates or account deactivations take effect immediately.
   - `StudentTimetableController.getCourseDetails` verifies the student actually selected the requested `courseId` (`403 COURSE_ACCESS_DENIED` otherwise).

---

## 4. Frontend Design Notes
- **Role-Routed SPA**: `ProtectedRoute` enforces client-side UX guards matching backend RBAC, showing a crisp `403 — Role Access Restricted` screen if a student navigates to `/admin`.
- **Dual Representation of Timetable**: `WeeklyTimetableGrid` renders `MONDAY`–`SATURDAY` columns with time-sorted, color-coded cards showing time, course code/title, room/building, faculty, and specialization badges; `CourseDetailsTable` renders complete structured rows including unscheduled seminar courses; `CourseDetailDrawer` loads live details on click.
- **Zero-Crash Error Handling**: `apiFetch` parses standardized `ApiError` responses into `ApiRequestError`, surfacing exact error codes (`409 STUDENT_TIME_CONFLICT`, `403 COURSE_ACCESS_DENIED`, `400 VALIDATION_FAILED`) directly in UI banners.
