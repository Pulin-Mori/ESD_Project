# Academic-ERP — Course Creation Module (ESD Mini Project)

A full-stack **Academic-ERP Course Creation & Management** web application built with **Spring Boot 3.3 (Java 17)**, **React 18 (Vite)**, and **MySQL 8.0**, featuring **Google OAuth 2.0** authentication, **Role-Based Access Control (RBAC)** (`ROLE_ADMIN` vs `ROLE_USER`), atomic `@Transactional` persistence, Admin-only course creation and safe course deletion, and centralized validation/exception handling (`@RestControllerAdvice`).

---

## 1. Streamlined Project Structure (Bare-Minimum Files)

```text
ESD Project/
├── backend/                                        # Spring Boot 3.3 (Java 17) Backend — 25 Java files
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/iiitb/academicerp/
│       │   │   ├── AcademicErpApplication.java     # Spring Boot entry point
│       │   │   ├── controller/                     # CourseController (/api/courses & /specialisations), AuthController
│       │   │   ├── service/                        # CourseService (@Transactional create, list, delete)
│       │   │   ├── repository/                     # CourseRepository, CourseScheduleRepository, EmployeeRepository, SpecialisationRepository
│       │   │   ├── entity/                         # 7 JPA Entities mapped 1:1 to MySQL tables
│       │   │   ├── dto/                            # CourseRequest (@Valid), CourseResponse, ApiErrorResponse (Java 17 records)
│       │   │   ├── mapper/                         # CourseMapper (Entity <-> DTO conversion)
│       │   │   ├── security/                       # SecurityConfig, JwtService (JWT + DB role lookup), JwtAuthenticationFilter, AppUserPrincipal
│       │   │   └── exception/                      # AppException + @RestControllerAdvice GlobalExceptionHandler
│       │   └── resources/
│       │       ├── application.properties          # MySQL + Google OAuth2 configuration
│       │       └── sql/
│       │           ├── create_academic_erp.sql     # 1. CREATE TABLE statements (no FKs / unique constraints)
│       │           ├── alter_academic_erp.sql      # 2. ALTER TABLE statements (all FKs & UNIQUE constraints)
│       │           └── insert_academic_erp.sql     # 3. Seed data (Departments, Employees, Specialisations, Courses)
│       └── test/
│           └── java/com/iiitb/academicerp/
│               └── AcademicErpIntegrationTest.java # Unified SQL + RBAC + Create + Delete + Error integration tests
├── frontend/                                       # React 18 (Vite) Frontend — 9 files in src/
│   ├── package.json
│   └── src/
│       ├── main.jsx                                # React root mount
│       ├── index.css                               # Application stylesheet
│       ├── api.js                                  # Axios client + all backend API functions
│       ├── App.jsx                                 # Routes, OAuth callback handler, ProtectedRoute & 403 screen
│       ├── context/AuthContext.jsx                 # Global user session & isAdmin state
│       ├── components/Navbar.jsx                   # Top bar with ADMIN / NORMAL USER badge & Sign Out
│       └── pages/
│           ├── LoginPage.jsx                       # Google OAuth 2.0 login page
│           ├── CourseListPage.jsx                  # Catalog, search/filter, and Admin Delete Course action
│           └── CreateCoursePage.jsx                # Admin Create Course form (details, dynamic schedules, multi-select prerequisites)
├── Academic_ERP_Project_Report.pdf                 # 6-page Project & Database Design Report
└── README.md
```

---

## 2. Step-by-Step Setup Instructions

### Step 1: Configure Google OAuth 2.0 Credentials
1. In [Google Cloud Console -> Credentials](https://console.cloud.google.com/apis/credentials), create an **OAuth 2.0 Web Application Client ID**:
   - **Authorized JavaScript origins:** `http://localhost:8080` and `http://localhost:5173`
   - **Authorized redirect URI:** `http://localhost:8080/login/oauth2/code/google`
   - Add your Admin and Normal User Gmail accounts under **OAuth consent screen -> Test users**.
2. Set your MySQL password and Google OAuth credentials in `backend/src/main/resources/application.properties`.

### Step 2: Run the 3 SQL Scripts in Order
Verify the Admin (`[Your_admin_email_id]` -> `Admin` department) and Normal User (`[Your_client_email_id]` -> `CSE` department) emails in `insert_academic_erp.sql`, then run:

```powershell
cd "d:\IIIT Bangalore\Sem-1\Enterprise Software development\ESD Project\backend\src\main\resources\sql"

mysql -u root -p -e "SOURCE create_academic_erp.sql"
mysql -u root -p -e "SOURCE alter_academic_erp.sql"
mysql -u root -p -e "SOURCE insert_academic_erp.sql"
```

### Step 3: Start Backend & Frontend

**Terminal 1 — Spring Boot Backend (`http://localhost:8080`):**
```powershell
cd "d:\IIIT Bangalore\Sem-1\Enterprise Software development\ESD Project\backend"
mvn spring-boot:run
```
*(Note: If the backend was already running before code updates, stop it with `Ctrl+C` and re-run `mvn spring-boot:run` so the new endpoints load.)*

**Terminal 2 — React Frontend (`http://localhost:5173`):**
```powershell
cd "d:\IIIT Bangalore\Sem-1\Enterprise Software development\ESD Project\frontend"
npm run dev
```

---

## 3. Testing Happy Path, Delete Course, RBAC & Exception Flows

| Scenario | How to Test | Expected Result |
| :--- | :--- | :--- |
| **Admin Login (`ROLE_ADMIN`)** | Sign in with `pulin.mori1@gmail.com` (`Admin` dept) | Green **`ADMIN`** badge, **Create Course** button, and **Delete** buttons on course cards |
| **Normal User Login (`ROLE_USER`)** | Sign in with `pulin.mori2@gmail.com` (`CSE` dept) or any non-admin Gmail | **`NORMAL USER`** badge; Create & Delete buttons hidden; visiting `/courses/new` shows `403 Forbidden` |
| **Create Course (Happy Path)** | Create `AI-605` with 2 schedules, 1 specialisation, and 2 prerequisites | **`201 Created`** — Saved atomically across 4 tables; shown at top of catalog |
| **Delete Independent Course (Happy Path)** | As Admin, click **Delete -> Confirm** on `AI-605` or `CS-513` | **`200 OK`** — Course and its cascaded schedule/specialisation/prerequisite links are deleted |
| **Delete Prerequisite Course (Protected Edge Case)** | As Admin, try deleting `CS-501` while `CS-513` requires it | **`409 Conflict`** — Red alert: *"Cannot delete course 'CS-501' because it is required as a prerequisite by: CS-513."* |
| **Duplicate `course_code`** | Create a course with existing code `cs-501` | **`409 Conflict`** — *"Course with code 'CS-501' already exists."* |
| **Schedule Room / Faculty Clash** | Book `Monday`, `09:30 - 11:00`, `R-101`, `Ramanujan Block` in `2026 Term 1` | **`400 Bad Request`** — Room/faculty clash detected and reported |
| **Invalid / Negative Inputs** | Send blank fields, `credits: -4`, `capacity: 0`, or inverted time `14:00 - 12:00` | **`400 Bad Request`** — Field-level validation errors returned (zero `500` errors) |
| **Unknown Specialisation / Prereq / Course ID** | Pass `specialisationId: 9999` or `DELETE /api/courses/9999` | **`404 Not Found`** — Transaction rolls back cleanly |
| **Normal User Calling `POST` or `DELETE`** | Call `POST /api/courses` or `DELETE /api/courses/3` with Normal User's JWT | **`403 Forbidden`** — Rejected by Spring Security RBAC |
