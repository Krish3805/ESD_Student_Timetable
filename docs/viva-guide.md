# Viva Voce Notes & Demo Walkthrough — 1.4 Student TimeTable

Organized directly around **Deliverable #3 (Individual Demo & Viva Voce)** from `CSE513B_ESD_Project_Deliverables.pdf`.

---

## 1. Live Demo Script (Deliverables #3a, #3b, #3c)

### Flow A — Google OAuth Login as Normal User (`STUDENT`: `kirshades@gmail.com`)
1. Open `http://localhost:5173/login` and click **Continue with Google**.
2. Choose `kirshades@gmail.com` in the Google account chooser (`prompt=select_account`).
3. Verify redirect to `/student/timetable` with `STUDENT` badge in the top navbar and Krish Vaghasiya's profile (`MT2026044`, `M.Tech CSE · Batch 2026`, `TS-CS`).
4. Show the **Weekly Class Schedule Grid** & **Selected Courses Table**:
   - `CS513` (*Enterprise Software Development*) — Mon & Wed `09:30 - 11:00`, Room `C-101` (`Ramanujan Block`), Prof. Ananya Rao, Specialisations `TS-CS`, `AI-DS`.
   - `CS511` (*Algorithms & Data Structures*) — Tue & Thu `11:15 - 12:45`, Room `A-204` (`Aryabhata Block`), Prof. Vikram Mehta, Specialisation `TS-CS`.
   - `CS602` (*Distributed Cloud Systems*) — Fri `14:00 - 15:30`, Room `L-302` (`Innovation Lab`), **co-taught by 2 faculty** (Prof. Ananya Rao & Prof. Siddharth Nair), **cross-listed in 2 specialisations** (`TS-CS`, `NC`).
   - `AI501` (*Machine Learning*) — Tue & Thu `09:30 - 11:00`, Room `R-201` (`Ramanujan Block`), Prof. Meera Iyer, Specialisation `AI-DS`.
   - `CS799` (*Independent Research Seminar*) — displayed cleanly in the **Unscheduled / Advisory Courses** banner + Course Details Table (edge case: selected course with 0 fixed weekly slots).
5. Demonstrate **Day filter**, **Specialisation filter**, **Search**, **Export CSV**, and **Print Timetable**.
6. Click any slot (e.g. `CS602`) to open the **Course Details Drawer** (`GET /api/student/courses/3`), showing full Faculty contacts, Room/Building schedule, Specialisations, Eligible Domains, and Enrollment capacity.

### Flow B — Google OAuth Login as Admin (`ADMIN`: `vaghasiyakrish63@gmail.com`)
1. Click **Sign Out**, click **Continue with Google**, and choose `vaghasiyakrish63@gmail.com`.
2. Observe redirect to `/admin` with `ADMIN` badge.
3. In **Student Timetables**, switch between `MT2026044 (Krish Vaghasiya)` and `MT2026099 (Riya Verma)` — showing that Riya's **0 selected courses** renders cleanly with an empty state (no crash).
4. In **Course Selections**, enroll Krish in `CS520 (DBMS)` (`Mon 14:00 - 15:30`, no clash) -> succeeds with `201 Created`, then drop it cleanly if restoring seed state.

### Flow C — Exception & Edge-Case Flows (Deliverable #3b — Zero `500` Errors)
1. **Unregistered Google Email**: Sign in with an unseeded Google email -> redirected to `/login?error=UNREGISTERED_EMAIL` with clear banner.
2. **Disabled Account**: `inactive.student@iiitb.ac.in` (`is_active = FALSE`) -> blocked cleanly (`ACCOUNT_DISABLED` on OAuth, `401 UNAUTHORIZED` on API).
3. **RBAC Role Restriction (`403 FORBIDDEN`)**: While logged in as `STUDENT`, visit `http://localhost:5173/admin` -> renders `403 — Role Access Restricted`. Calling `/api/admin/overview` returns `403 FORBIDDEN` JSON.
4. **Horizontal Course Access Control (`403 COURSE_ACCESS_DENIED`)**: Logged in as Krish (`STUDENT`), request `GET /api/student/courses/6` (`CS520`, which Krish has NOT selected) -> `403 COURSE_ACCESS_DENIED`.
5. **Invalid / Missing Course ID (`400 / 404`)**:
   - `GET /api/student/courses/99999` -> `404 COURSE_NOT_FOUND`
   - `GET /api/student/courses/abc` -> `400 INVALID_PARAMETER_TYPE`
6. **Student Timetable Clash on Enrollment (`409 STUDENT_TIME_CONFLICT`)**:
   - In Admin **Course Selections**, try enrolling Krish (`MT2026044`) into `CS690` (*Cloud Security Engineering*, `Tue 09:30 - 11:00`) -> backend rejects with **`409 STUDENT_TIME_CONFLICT`** because Krish already has `AI501` on `TUESDAY 09:30 - 11:00`.
7. **Course Capacity Exceeded (`409 COURSE_CAPACITY_EXCEEDED`)**:
   - Try enrolling Krish into `CS705` (seeded at `2 / 2` capacity) -> **`409 COURSE_CAPACITY_EXCEEDED`**.
8. **Duplicate Enrollment (`409 ALREADY_ENROLLED`)**:
   - Try enrolling Krish into `CS513` again -> **`409 ALREADY_ENROLLED`**.
9. **Schedule & Room Validation (`400` / `409`)**:
   - Adding a slot in `C-101` (`Ramanujan Block`) on `MONDAY 10:00 - 11:30` -> **`409 ROOM_TIME_CONFLICT`**.
   - Choosing `SUNDAY` -> **`400 INVALID_DAY`**, or `15:00 - 13:00` -> **`400 INVALID_TIME_RANGE`**.
10. **Admin Self-Lockout Prevention (`400 SELF_LOCKOUT_PREVENTED`)**:
    - Clicking **Active (Disable)** on the currently logged-in Admin account (`vaghasiyakrish63@gmail.com`) -> blocked with `400 SELF_LOCKOUT_PREVENTED`.

---

## 2. Deliverable #3d — "Where to Change the Software?" Viva Cheat Sheet

Examiners often ask: *"If we want to add or modify feature X, list every file in the codebase that must change."*

### Scenario 1: Add a new attribute to Course Details (e.g., `syllabus_url` or `delivery_mode` like `HYBRID` / `IN_PERSON`)
1. **Database SQL**:
   - [create_student_timetable.sql](../database/create_student_timetable.sql): Add column (and `CHECK` constraint if enum-like) on `courses`.
   - [insert_student_timetable.sql](../database/insert_student_timetable.sql): Populate values on seeded rows.
2. **Backend Entity**:
   - [Course.java](../backend/src/main/java/com/iiitb/studenttimetable/entity/Course.java): Add field, `@Column`, getter & setter.
3. **Backend DTO & Mapper**:
   - [StudentCourseDetailDto.java](../backend/src/main/java/com/iiitb/studenttimetable/dto/StudentCourseDetailDto.java) and [AdminCatalogCourseDto.java](../backend/src/main/java/com/iiitb/studenttimetable/dto/AdminCatalogCourseDto.java): Add field to records.
   - [StudentTimetableMapper.java](../backend/src/main/java/com/iiitb/studenttimetable/mapper/StudentTimetableMapper.java): Map `course.getDeliveryMode()` inside `toCourseDetail(...)`.
   - [AdminManagementService.java](../backend/src/main/java/com/iiitb/studenttimetable/service/AdminManagementService.java): Pass field in `getOverview()`.
4. **Frontend Type & Components**:
   - [erp.ts](../frontend/src/types/erp.ts): Add field to `StudentCourseDetail` & `AdminCatalogCourse`.
   - [CourseDetailDrawer.tsx](../frontend/src/components/CourseDetailDrawer.tsx) & [CourseDetailsTable.tsx](../frontend/src/components/CourseDetailsTable.tsx): Render badge/link.
5. **Automated Tests**:
   - [test-data.sql](../backend/src/test/resources/test-data.sql) & [StudentTimetableIntegrationTest.java](../backend/src/test/java/com/iiitb/studenttimetable/StudentTimetableIntegrationTest.java): Assert new JSON field.

### Scenario 2: Add a new Filter (e.g., Filter Student Timetable by `term` / `year`)
1. **Backend Controller & Service**:
   - [StudentTimetableController.java](../backend/src/main/java/com/iiitb/studenttimetable/controller/StudentTimetableController.java): Add `@RequestParam(required = false) String term, @RequestParam(required = false) Integer year` to `getMyTimetable(...)`.
   - [StudentTimetableService.java](../backend/src/main/java/com/iiitb/studenttimetable/service/StudentTimetableService.java): Filter `enrollments` by `term` and `year` before building `selectedCourses` and `timetableEntries`.
2. **Frontend**:
   - [StudentTimetablePage.tsx](../frontend/src/pages/StudentTimetablePage.tsx): Add term dropdown state and pass query params or filter `filteredEntries` / `filteredCourses`.

### Scenario 3: Add a new RBAC Role (e.g., `FACULTY` or `TA`)
1. **Database SQL**: Update `chk_user_accounts_role` in [create_student_timetable.sql](../database/create_student_timetable.sql).
2. **Security Enum**: Add role to [Role.java](../backend/src/main/java/com/iiitb/studenttimetable/security/Role.java).
3. **URL & Method Security**: Add `.requestMatchers("/api/faculty/**").hasRole("FACULTY")` in [SecurityConfig.java](../backend/src/main/java/com/iiitb/studenttimetable/security/SecurityConfig.java).
4. **OAuth Login Validation**: Update [OAuth2LoginSuccessHandler.java](../backend/src/main/java/com/iiitb/studenttimetable/security/OAuth2LoginSuccessHandler.java) for profile checks.
5. **Frontend**: Update `Role` union in [erp.ts](../frontend/src/types/erp.ts), routes in [App.tsx](../frontend/src/App.tsx), and post-login redirect in [OAuthCallbackPage.tsx](../frontend/src/pages/OAuthCallbackPage.tsx).

### Scenario 4: Add a new Business Validation / Custom Exception (e.g., Credit Cap per Term)
1. **Exception**: Throw `ConflictException("CREDIT_LIMIT_EXCEEDED", ...)` or create a custom exception in `exception/` and register it in [GlobalExceptionHandler.java](../backend/src/main/java/com/iiitb/studenttimetable/exception/GlobalExceptionHandler.java).
2. **Service Rule**: Add total-credits calculation inside `AdminManagementService.enrollStudent(...)`.
3. **Frontend**: Already handled automatically by `formatApiError(...)` in [client.ts](../frontend/src/api/client.ts).

### Scenario 5: Change Database Name, Credentials, Ports, or Google OAuth Client
1. **Environment / Config**: `.env` and [application.properties](../backend/src/main/resources/application.properties) (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `FRONTEND_URL`).
2. **CORS**: [CorsConfig.java](../backend/src/main/java/com/iiitb/studenttimetable/config/CorsConfig.java).
3. **Frontend API Base**: `VITE_API_BASE_URL` in [client.ts](../frontend/src/api/client.ts) and proxy in [vite.config.ts](../frontend/vite.config.ts).
4. **Google Cloud Console**: Authorized origins + Redirect URI (`http://localhost:8080/login/oauth2/code/google`).
