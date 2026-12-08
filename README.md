# Academic ERP — 1.4 Student TimeTable

Enterprise Software Development (`CSE513B`) Mini Project implementing **Problem Statement 1.4: Student TimeTable** with **Google OAuth 2.0 + Role-Based Access Control (RBAC)** (`ADMIN` and `STUDENT`), comprehensive input validation & exception handling (zero unhandled `500` errors on expected failures), modular MySQL 8.0 / MariaDB DDL/DML scripts, and a React + TypeScript frontend.

---

## 1. Problem Statement & Deliverables Coverage

**Allocated Slice (1.4 Student TimeTable):**
> *"Display the timetable of a student on the basis of the courses that particular student has selected. Also display the Course Details including the Faculty, Room Number and Specialization."*

| Deliverable | Requirement | Artifact / Implementation |
|---|---|---|
| **#1a** | Web frontend implementing assigned functionality | React 18 + TypeScript + Vite SPA in [frontend/](frontend/) |
| **#1b** | Backend software as per class design | Spring Boot 3.5.5 layered architecture (`entity`, `repository`, `dto`, `mapper`, `service`, `controller`, `exception`, `security`, `config`) in [backend/](backend/) |
| **#1c & #1d** | Google OAuth with RBAC (`Admin` & `Normal User`) using separate emails | `ADMIN`: `vaghasiyakrish63@gmail.com` · `STUDENT` (Normal User): `kirshades@gmail.com` |
| **#1e & #1f** | Full error & edge-case handling beyond happy path (no `500` errors) | `@RestControllerAdvice` in [GlobalExceptionHandler.java](backend/src/main/java/com/iiitb/studenttimetable/exception/GlobalExceptionHandler.java), Bean Validation, horizontal course ownership check, room/faculty/student clash detection, capacity & domain eligibility checks |
| **#2** | Single PDF with UML Class Diagram, OR Mapping & SQL scripts | [MT2026044 - Database Design Report.pdf](deliverables/MT2026044%20-%20Database%20Design%20Report.pdf) + SQL scripts in [database/](database/) |
| **#3** | Individual Demo flows & Viva architecture notes | [viva-guide.md](docs/viva-guide.md) & [architecture-notes.md](docs/architecture-notes.md) |

---

## 2. Project Structure

```
ESD Krish/
├── database/
│   ├── create_student_timetable.sql      # Tables, PKs, column types, NOT NULL, UNIQUE & CHECK constraints
│   ├── alter_student_timetable.sql       # Foreign keys, composite UNIQUE constraints & performance indexes
│   └── insert_student_timetable.sql      # Seed data: Admin + Student accounts, courses, faculty, rooms, edge cases
├── backend/                              # Spring Boot 3.5.5 + Java 17 + Maven
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/iiitb/studenttimetable/
│       │   ├── config/                   # CORS configuration
│       │   ├── controller/               # AuthController, StudentTimetableController, AdminController
│       │   ├── dto/                      # Java record DTOs + ApiError
│       │   ├── entity/                   # 12 JPA entities scoped to 1.4 Student TimeTable + RBAC
│       │   ├── exception/                # Custom 4xx exceptions + GlobalExceptionHandler
│       │   ├── mapper/                   # StudentTimetableMapper (Entity -> DTO)
│       │   ├── repository/               # 12 Spring Data JPA repositories with JOIN FETCH queries
│       │   ├── security/                 # Google OAuth2 handlers, JWT service/filter, RBAC rules
│       │   └── service/                  # AuthService, StudentTimetableService, AdminManagementService, TimeSlotUtils
│       └── test/                         # Unit + MockMvc RBAC, clash & exception integration tests
├── frontend/                             # React 18 + TypeScript + Vite
│   └── src/
│       ├── api/client.ts                 # Fetch wrapper with Bearer JWT & ApiRequestError
│       ├── components/                   # Navbar, ProtectedRoute, WeeklyTimetableGrid, CourseDetailsTable, CourseDetailDrawer
│       ├── context/AuthContext.tsx       # Auth state & profile resolution
│       └── pages/                        # LoginPage, OAuthCallbackPage, StudentTimetablePage, AdminDashboardPage
├── deliverables/
│   ├── MT2026044 - Database Design Report.pdf # Standalone DB Report: UML + OR Mapping + Schema + SQL
│   └── MT2026044 - ESD Project Report.pdf     # Full Project Report (<= 10 pages, screenshots, API contracts)
├── docs/
│   ├── viva-guide.md                     # Live demo script & Deliverable #3d modification guide
│   ├── architecture-notes.md             # Engineering decisions & implementation notes
│   └── setup-guide.md                    # Clean ZIP packaging & Linux/Windows fresh-PC setup guide
├── scripts/
│   ├── init-db.sh / init-db.ps1          # Executes create -> alter -> insert scripts (Linux & Windows)
│   ├── run-backend.sh / run-backend.ps1  # Runs Spring Boot on :8080 (auto-loads .env)
│   └── run-frontend.sh / run-frontend.ps1# Starts Vite dev server on :5173
├── .env.example
└── README.md
```

---

## 3. Setup Guide

### Step A: MySQL 8.0 / MariaDB Database Setup
1. Ensure MySQL 8.0 or MariaDB is running (works on both Linux MariaDB and Windows MySQL).
2. As `root`, create the isolated database and grant privileges (keeps any existing `academic_erp` database untouched):
   ```sql
   CREATE DATABASE IF NOT EXISTS academic_erp_student
       CHARACTER SET utf8mb4
       COLLATE utf8mb4_unicode_ci;
   CREATE USER IF NOT EXISTS 'ESD'@'localhost' IDENTIFIED BY 'ESD';
   GRANT ALL PRIVILEGES ON academic_erp_student.* TO 'ESD'@'localhost';
   FLUSH PRIVILEGES;
   ```
3. Initialize schema and seed data in order:
   - **Linux:** `./scripts/init-db.sh`
   - **Windows (PowerShell):** `.\scripts\init-db.ps1`

### Step B: Google Cloud Console OAuth 2.0 Credentials
1. Open [Google Cloud Console — Credentials](https://console.cloud.google.com/apis/credentials).
2. Configure **OAuth consent screen** (`External` -> `Testing`) and add both project emails under **Test users**:
   - `vaghasiyakrish63@gmail.com` (`ADMIN`)
   - `kirshades@gmail.com` (`STUDENT`)
3. Create **OAuth client ID -> Web application** with:
   - **Authorized JavaScript origins**: `http://localhost:5173`, `http://localhost:8080`
   - **Authorized redirect URI**: `http://localhost:8080/login/oauth2/code/google`
4. Copy `.env.example` to `.env` in the repository root and set `DB_URL` (`jdbc:mariadb://localhost:3306/academic_erp_student` for MariaDB or `jdbc:mysql://...` for MySQL), `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, and a 32+ char `JWT_SECRET`.

### Step C: Run Backend (`http://localhost:8080`) & Frontend (`http://localhost:5173`)
```bash
# Linux (Terminal 1 & 2)
./scripts/run-backend.sh
./scripts/run-frontend.sh
```
*(On Windows PowerShell, use `.\scripts\run-backend.ps1` and `.\scripts\run-frontend.ps1`.)*

---

## 4. Automated Test & Build Verification

Run all backend unit and MockMvc integration tests (uses isolated in-memory H2 in MySQL compatibility mode):
```bash
cd backend
mvn test
```

Typecheck and bundle the React frontend:
```bash
cd frontend
npm run build
```

---

## 5. REST API & Standardized Error Matrix

| Method | Endpoint | Allowed Role | Purpose |
|---|---|---|---|
| `GET` | `/api/auth/status` | Public | Reports whether Google OAuth2 credentials are configured |
| `GET` | `/api/auth/me` | Authenticated | Returns logged-in user's profile, RBAC role, and linked student metadata |
| `GET` | `/api/student/timetable` | `STUDENT` | Returns logged-in student's profile, selected courses, weekly schedule, and unscheduled courses |
| `GET` | `/api/student/courses/{courseId}` | `STUDENT` | Returns complete details (faculty, rooms, specializations, eligible domains) for a selected course (`403` otherwise) |
| `GET` | `/api/admin/overview` | `ADMIN` | Returns all students, course catalog, faculty, specializations, enrollments, and OAuth users |
| `GET` | `/api/admin/students/{studentId}/timetable` | `ADMIN` | Inspects any student's timetable |
| `GET` | `/api/admin/courses/{courseId}` | `ADMIN` | Inspects any course's complete details |
| `POST` | `/api/admin/enrollments` | `ADMIN` | Enrolls a student in a course (`409` on duplicate, capacity full, or student schedule clash) |
| `DELETE` | `/api/admin/enrollments/{enrollmentId}` | `ADMIN` | Drops a student's course enrollment |
| `POST` | `/api/admin/schedules` | `ADMIN` | Adds a course slot (`409` on room, faculty, or enrolled-student time clash) |
| `DELETE` | `/api/admin/schedules/{scheduleId}` | `ADMIN` | Removes a course schedule slot |
| `POST` | `/api/admin/faculty-courses` | `ADMIN` | Assigns a faculty member to a course (`409` on duplicate or faculty schedule clash) |
| `POST` | `/api/admin/users` | `ADMIN` | Provisions a Google OAuth email & RBAC role |
| `PATCH` | `/api/admin/users/{userId}` | `ADMIN` | Updates role/active status (`400 SELF_LOCKOUT_PREVENTED` protects active Admin) |

**Error Codes (all emit JSON `ApiError`, never `500` on expected failures):**
- `400`: `VALIDATION_FAILED`, `CONSTRAINT_VIOLATION`, `INVALID_DAY`, `INVALID_TIME_SLOT`, `INVALID_TIME_RANGE`, `INVALID_PARAMETER_TYPE`, `MISSING_PARAMETER`, `MALFORMED_REQUEST_BODY`, `STUDENT_ID_REQUIRED`, `SELF_LOCKOUT_PREVENTED`
- `401`: `UNAUTHORIZED`
- `403`: `FORBIDDEN`, `COURSE_ACCESS_DENIED`, `STUDENT_PROFILE_MISSING`, `ACCOUNT_DISABLED`
- `404`: `STUDENT_NOT_FOUND`, `COURSE_NOT_FOUND`, `FACULTY_NOT_FOUND`, `ENROLLMENT_NOT_FOUND`, `SCHEDULE_NOT_FOUND`, `USER_NOT_FOUND`, `ENDPOINT_NOT_FOUND`
- `409`: `ALREADY_ENROLLED`, `COURSE_CAPACITY_EXCEEDED`, `DOMAIN_NOT_ELIGIBLE`, `STUDENT_TIME_CONFLICT`, `ROOM_TIME_CONFLICT`, `FACULTY_TIME_CONFLICT`, `ALREADY_ASSIGNED`, `EMAIL_ALREADY_EXISTS`, `STUDENT_ALREADY_LINKED`, `DATA_INTEGRITY_CONFLICT`
