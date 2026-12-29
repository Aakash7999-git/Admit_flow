# AdmitFlow – Backend

Spring Boot 3.x REST API skeleton for **AdmitFlow** (Kalinga Public School Admission Management System).

## Tech Stack
- Java 21 (compatible LTS)
- Spring Boot 3.4.5
- Maven
- Spring Web, Spring Boot Actuator, Spring Data JPA, Bean Validation
- PostgreSQL Driver (H2 in `test` scope for automated context tests)

## Package Structure
```text
src/main/java/com/admitflow/
├── config/          # Shared configuration (e.g., CORS)
├── controller/      # REST controllers (currently /api/health)
├── service/         # Business service interfaces (future phases)
│   └── impl/        # Business service implementations (future phases)
├── repository/      # Spring Data JPA repositories (future phases)
├── entity/          # JPA entities (future phases)
├── dto/
│   ├── request/     # Incoming request DTOs
│   └── response/    # Outgoing response DTOs
├── exception/       # Custom exceptions and global error handler
├── security/        # Authentication & authorization (future phases)
└── AdmitFlowApplication.java
```

## Environment Variables
Copy the root `.env.example` to `.env` or export these variables before running:

| Variable | Default | Description |
|----------|---------|-------------|
| `SERVER_PORT` | `8080` | HTTP port for Spring Boot |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/admit_flow` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `admit_user` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | *(empty)* | Database password (required for PostgreSQL) |
| `SPRING_JPA_DDL_AUTO` | `validate` | Hibernate schema mode |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` | Allowed frontend origins |

## Run Locally
Start PostgreSQL first from the repository root (`docker compose up -d`), then run:

```bash
cd backend
mvn spring-boot:run
```

## Run Tests
The test suite uses an in-memory H2 database (`test` profile), so it runs without PostgreSQL:

```bash
cd backend
mvn test
```

## Health Endpoints
- `GET http://localhost:8080/api/health` → Basic JSON status from `HealthController`
- `GET http://localhost:8080/actuator/health` → Spring Boot Actuator health (`UP` when DB is reachable)
