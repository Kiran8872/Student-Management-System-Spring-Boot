# Student Management System (Spring Boot Module)

Full documentation is available in the repository root [README.md](../README.md).

## Quick Start

```bash
# Run automated tests (uses H2 in-memory MySQL mode)
./mvnw clean test   # or .\mvnw.cmd clean test on Windows

# Run the Spring Boot application against MySQL
./mvnw spring-boot:run
```

## Configuration

Copy `src/main/resources/application.properties.example` or set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_ADMIN_USERNAME`, and `APP_ADMIN_PASSWORD` environment variables before starting the application.
