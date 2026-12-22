# API Documentation

Base URL (local): `http://localhost:8080`

> Currently only health-check endpoints exist in this initial skeleton. Domain endpoints will be documented here as they are approved and implemented.

## 1. Application Health
- **Method:** `GET`
- **Path:** `/api/health`
- **Purpose:** Verify the Spring Boot REST controller is running and reachable from the frontend.
- **Sample Response (`200 OK`):**
  ```json
  {
    "status": "UP",
    "application": "AdmitFlow",
    "timestamp": "2026-12-22T12:00:00Z"
  }
  ```

## 2. Spring Boot Actuator Health
- **Method:** `GET`
- **Path:** `/actuator/health`
- **Purpose:** Verify application and database health status.
- **Sample Response (`200 OK` when PostgreSQL is reachable):**
  ```json
  {
    "status": "UP"
  }
  ```
