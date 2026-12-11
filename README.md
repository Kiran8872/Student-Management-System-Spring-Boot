# EduTrack — Student Management System

A full-stack **Student Management System** built with **Java 21**, **Spring Boot 4.1**, **Spring MVC**, **Spring Data JPA / Hibernate**, **Spring Security**, **MySQL**, **Thymeleaf**, and **Bootstrap 5**.

Designed and built by **Kiran8872** with an administrative analytics dashboard, complete student profile fields, search/filter/sort/pagination, REST APIs, Bean Validation, global exception handling, Spring Security authentication, and an automated test suite.

---

## 1. Project Overview

EduTrack Student Management System provides academic administrators with a responsive web portal and a structured RESTful API to manage student enrollments end to end. It enforces unique registration numbers, validates all incoming data, derives real-time dashboard statistics directly from MySQL, and protects administrative routes with BCrypt-hashed authentication.

---

## 2. Features

- **Student CRUD & Profile View**
  - Register new students with full academic and personal details: `id`, `registrationNumber` (unique), `fullName`, `email`, `phoneNumber`, `department`, `course`, `yearOfStudy`, `dateOfBirth`, and `address` (plus `createdAt` / `updatedAt` audit timestamps).
  - View paginated student directory, inspect individual student profiles, edit existing records, and delete records with a confirmation modal.
- **Database-Driven Dashboard**
  - Live total student count, active departments count, recent registrations (last 7 days), department-wise distribution breakdown with percentages, and latest 5 enrolled students.
- **Search, Filtering, Sorting & Pagination**
  - Case-insensitive search across full name, registration number, email, and course.
  - Department dropdown filtering, allowlisted multi-field sorting (`createdAt`, `fullName`, `registrationNumber`, `department`, `yearOfStudy`), and server-side pagination via Spring Data JPA `Pageable`.
- **RESTful APIs**
  - JSON endpoints under `/api/students` for creating, listing, searching, retrieving, updating, and deleting students with structured `ApiResponse` and `ApiErrorResponse` payloads.
- **Validation & Global Exception Handling**
  - Jakarta Bean Validation (`@NotBlank`, `@Email`, `@Pattern`, `@Min`, `@Max`, `@Past`) on DTOs.
  - Duplicate registration number detection (`409 Conflict` in REST, inline field error in UI).
  - Dedicated `@RestControllerAdvice` for REST APIs and `@ControllerAdvice` for MVC views.
- **Spring Security**
  - Custom login page (`/login`), CSRF-protected logout (`/logout`), BCrypt password hashing (`BCryptPasswordEncoder`), protected `/dashboard` and `/students/**` routes, and stateless HTTP Basic authentication for `/api/**`.

---

## 3. Technology Stack

- **Language:** Java 21 (LTS)
- **Framework:** Spring Boot 4.1.0 (Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation)
- **ORM / Database:** Hibernate ORM, MySQL 8+ (H2 in MySQL mode for automated tests)
- **Frontend:** Thymeleaf, Thymeleaf Spring Security Extras, HTML5, CSS3, Bootstrap 5.3, Font Awesome 6.5
- **Build Tool:** Apache Maven 3.9+
- **Testing:** JUnit 5, Mockito, Spring Boot Test (`@SpringBootTest`, `@DataJpaTest`, `@WebMvcTest`, `MockMvc`)

---

## 4. Project Architecture

The application follows a clean, layered architecture with constructor-based dependency injection:

```
HTTP / Browser / REST Client
          │
          ▼
  SecurityFilterChain (Form Login for UI, HTTP Basic for /api/**)
          │
          ▼
   Controller Layer (DashboardController, StudentController, StudentRestController)
          │  uses DTOs & Bean Validation
          ▼
    Service Layer (StudentService / StudentServiceImpl)
          │  enforces business rules & transactions
          ▼
  Repository Layer (StudentRepository extends JpaRepository)
          │
          ▼
     Entity Layer (Student) ──► MySQL Database
```

Global cross-cutting concerns are handled by `RestExceptionHandler` (`@RestControllerAdvice`) and `MvcExceptionHandler` (`@ControllerAdvice`).

---

## 5. Folder Structure

```text
StudentManagementSystem-main/
├── README.md
├── .gitignore
└── StudentManagementSystem/
    ├── .mvn/wrapper/
    │   └── maven-wrapper.properties
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    └── src/
        ├── main/
        │   ├── java/com/kiran/edutrack/
        │   │   ├── StudentManagementSystemApplication.java
        │   │   ├── config/
        │   │   │   ├── DataSeeder.java
        │   │   │   └── SecurityConfig.java
        │   │   ├── controller/
        │   │   │   ├── DashboardController.java
        │   │   │   ├── StudentController.java
        │   │   │   └── api/StudentRestController.java
        │   │   ├── dto/
        │   │   │   ├── ApiErrorResponse.java
        │   │   │   ├── ApiResponse.java
        │   │   │   ├── DashboardStatsDto.java
        │   │   │   ├── DepartmentCountDto.java
        │   │   │   ├── StudentMapper.java
        │   │   │   ├── StudentRequestDto.java
        │   │   │   └── StudentResponseDto.java
        │   │   ├── entity/
        │   │   │   └── Student.java
        │   │   ├── exception/
        │   │   │   ├── DuplicateRegistrationNumberException.java
        │   │   │   ├── MvcExceptionHandler.java
        │   │   │   ├── RestExceptionHandler.java
        │   │   │   └── StudentNotFoundException.java
        │   │   ├── repository/
        │   │   │   └── StudentRepository.java
        │   │   ├── service/
        │   │   │   ├── StudentService.java
        │   │   │   └── impl/StudentServiceImpl.java
        │   │   └── util/
        │   │       └── PaginationUtils.java
        │   └── resources/
        │       ├── application.properties
        │       ├── application.properties.example
        │       ├── static/css/app.css
        │       ├── static/js/app.js
        │       └── templates/
        │           ├── fragments/layout.html
        │           ├── dashboard.html
        │           ├── error.html
        │           ├── index.html
        │           ├── login.html
        │           ├── student-details.html
        │           ├── student-form.html
        │           └── students.html
        └── test/
            ├── java/com/kiran/edutrack/
            │   ├── SecurityAndFunctionalIntegrationTest.java
            │   ├── StudentManagementSystemApplicationTests.java
            │   ├── controller/
            │   │   ├── DashboardControllerTest.java
            │   │   ├── StudentControllerTest.java
            │   │   └── api/StudentRestControllerTest.java
            │   ├── repository/
            │   │   └── StudentRepositoryTest.java
            │   └── service/
            │       └── StudentServiceImplTest.java
            └── resources/
                └── application.properties
```

---

## 6. Prerequisites

- **Java Development Kit (JDK):** 21 or higher
- **Apache Maven:** 3.9+ (installed `mvn` executable)
- **MySQL Server:** 8.0+ (required to run the application locally against MySQL; automated tests run with an in-memory H2 database in MySQL mode)

---

## 7. MySQL Database Setup

Create the database in MySQL (or let the JDBC URL's `createDatabaseIfNotExist=true` create it automatically if your MySQL user has `CREATE` privileges):

```sql
CREATE DATABASE IF NOT EXISTS studentdb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically creates and updates the `students` table with primary keys, unique constraints on `registration_number`, and indexes on `registration_number`, `department`, and `full_name`.

---

## 8. Configuration Instructions

Never commit real database passwords or admin credentials to version control. Configure sensitive values using environment variables or copy `StudentManagementSystem/src/main/resources/application.properties.example`:

```properties
spring.application.name=edutrack-student-management-system
server.port=8080

spring.datasource.url=jdbc:mysql://localhost:3306/studentdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.open-in-view=false

app.security.admin.username=your_admin_username
app.security.admin.password=your_strong_admin_password
app.seed.enabled=false
```

> **Production Database Security:** The default `DB_URL` uses `useSSL=false` for local development convenience. For remote or production MySQL deployments, override `DB_URL` with `sslMode=REQUIRED` (or `useSSL=true`) to encrypt database traffic.

### Supported Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `SERVER_PORT` | `8080` | HTTP server port |
| `DB_URL` | `jdbc:mysql://localhost:3306/studentdb?...` | MySQL JDBC connection URL |
| `DB_USERNAME` | *(required)* | MySQL username (must be explicitly configured) |
| `DB_PASSWORD` | *(required)* | MySQL password (must be explicitly configured) |
| `APP_ADMIN_USERNAME` | *(required)* | Admin login username (no default fallback) |
| `APP_ADMIN_PASSWORD` | *(required)* | Admin login password (BCrypt-encoded at startup; no default fallback) |
| `APP_SEED_ENABLED` | `false` | Set to `true` to seed 6 sample students if `students` table is empty |

---

## 9. How to Run the Application

1. Navigate to the Maven module directory:
   ```bash
   cd StudentManagementSystem
   ```
2. Set your MySQL and admin credentials as environment variables (PowerShell example):
   ```powershell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_mysql_password"
   $env:APP_ADMIN_USERNAME="admin"
   $env:APP_ADMIN_PASSWORD="your_admin_password"
   ```
3. Build and run with the Maven Wrapper (or `mvn spring-boot:run`):
   ```bash
   ./mvnw spring-boot:run
   ```
   On Windows PowerShell:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Open in your browser:
   - Public Home: `http://localhost:8080/`
   - Login Page: `http://localhost:8080/login`
   - Dashboard: `http://localhost:8080/dashboard`
   - Student Directory: `http://localhost:8080/students`

---

## 10. REST API Documentation

All `/api/students/**` endpoints require HTTP Basic authentication using your configured `APP_ADMIN_USERNAME` and `APP_ADMIN_PASSWORD` (`-u <username>:<password>`).

> **Deployment Security Note:** The `/api/**` security chain uses stateless HTTP Basic authentication with CSRF disabled (appropriate for non-browser API clients). In any deployed or production environment, **HTTPS/TLS is mandatory** so Basic credentials are encrypted in transit—never expose HTTP Basic over plain public HTTP.

| Method | Endpoint | Description | Success Status |
|--------|----------|-------------|----------------|
| `POST` | `/api/students` | Create a new student | `201 Created` |
| `GET` | `/api/students` | List students (paginated, sorted, filtered) | `200 OK` |
| `GET` | `/api/students/{id}` | Retrieve a single student by ID | `200 OK` |
| `PUT` | `/api/students/{id}` | Update an existing student | `200 OK` |
| `DELETE` | `/api/students/{id}` | Delete a student by ID | `200 OK` |
| `GET` | `/api/students/search` | Search by `keyword` & `department` | `200 OK` |

### Example: Create a Student

```bash
curl -X POST http://localhost:8080/api/students \
  -u your_admin_username:your_admin_password \
  -H "Content-Type: application/json" \
  -d '{
    "registrationNumber": "REG-2026-101",
    "fullName": "Kavya Menon",
    "email": "kavya.menon@university.edu",
    "phoneNumber": "+91 9876501234",
    "department": "Computer Science",
    "course": "B.Tech Computer Science",
    "yearOfStudy": 2,
    "dateOfBirth": "2005-03-18",
    "address": "14 Residency Road, Bengaluru, Karnataka"
  }'
```

### Example: Search & Paginate Students

```bash
curl -u your_admin_username:your_admin_password \
  "http://localhost:8080/api/students/search?keyword=Kavya&department=Computer%20Science&page=0&size=5&sortBy=fullName&sortDir=asc"
```

### Example: Update a Student

```bash
curl -X PUT http://localhost:8080/api/students/1 \
  -u your_admin_username:your_admin_password \
  -H "Content-Type: application/json" \
  -d '{
    "registrationNumber": "REG-2026-001",
    "fullName": "Aarav Sharma",
    "email": "aarav.sharma@university.edu",
    "phoneNumber": "+91 9876543210",
    "department": "Data Science",
    "course": "B.Tech Data Science",
    "yearOfStudy": 4,
    "dateOfBirth": "2004-05-14",
    "address": "42 MG Road, Bengaluru, Karnataka"
  }'
```

### Example: Delete a Student

```bash
curl -X DELETE http://localhost:8080/api/students/1 -u your_admin_username:your_admin_password
```

---

## 11. Screenshots

### Admin Login
![EduTrack Admin Login](docs/screenshots/login.png)

### Administrative Dashboard
![EduTrack Dashboard](docs/screenshots/dashboard.png)

### Student Directory
![EduTrack Student Directory](docs/screenshots/students.png)

### Register / Edit Student Form
![EduTrack Student Form](docs/screenshots/student-form.png)

### Student Profile Details
![EduTrack Student Profile](docs/screenshots/student-details.png)

---

## 12. Testing Instructions

Automated tests use **JUnit 5**, **Mockito**, `MockMvc`, and an **H2 in-memory database** configured in MySQL compatibility mode (`src/test/resources/application.properties`), so the test suite runs cleanly even without a local MySQL instance running.

From the `StudentManagementSystem/` directory:

```bash
./mvnw clean test
# On Windows:
.\mvnw.cmd clean test
```

Test coverage includes:
- `StudentServiceImplTest`: Unit tests for CRUD, normalization, duplicate registration checks, not-found errors, and dashboard stats aggregation.
- `StudentRepositoryTest`: `@DataJpaTest` tests for JPA queries, unique registration constraints, search/filter, and department aggregation.
- `DashboardControllerTest`: `@WebMvcTest` tests for public routes, authentication redirects, and dashboard model rendering.
- `StudentControllerTest`: `@WebMvcTest` tests for CRUD forms, validation failures, duplicate registration handling, 404 error views, and CSRF-protected delete.
- `StudentRestControllerTest`: `@WebMvcTest` tests for REST endpoints, HTTP status codes (`201`, `200`, `400`, `401`, `404`, `409`), and JSON error payloads.
- `SecurityAndFunctionalIntegrationTest`: End-to-end `@SpringBootTest` + `MockMvc` tests covering BCrypt hashing, unauthorized route blocking, CSRF enforcement, login/logout session invalidation, MVC CRUD, search/pagination, duplicate registration handling, and REST API CRUD/error responses.
- `StudentManagementSystemApplicationTests`: Full `@SpringBootTest` context load verification.

### Live MySQL Verification

Verified live against **MySQL Community Server (26.10.0)** on `localhost:3306` (`studentdb`):
- Hibernate DDL generated the `students` table (`BIGINT AUTO_INCREMENT` PK, `UNIQUE` `registration_number`, and indexes on `department` and `full_name`).
- `DataSeeder` populated 6 initial student records on startup.
- Verified end-to-end `POST` (create), `409` duplicate registration rejection, `PUT` (update), `GET /search`, and `DELETE` against real MySQL persistence.

---

## 13. Future Improvements

- Database-backed multi-user roles (`ADMIN`, `FACULTY`, `REGISTRAR`) with account management UI.
- CSV / Excel export for filtered student reports.
- Course enrollment & attendance tracking module with JPA `@ManyToOne` / `@ManyToMany` relationships.
- OpenAPI / Swagger UI documentation (`springdoc-openapi`).
- Docker Compose configuration for one-command App + MySQL startup.

---

## 14. Author

- **Author:** **Kiran8872**
- **Repository:** `https://github.com/Kiran8872/Student-Management-System-Spring-Boot`
