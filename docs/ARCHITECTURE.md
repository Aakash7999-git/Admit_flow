# Architecture Overview

**AdmitFlow** follows a standard three-tier architecture designed to keep backend, frontend, and database concerns cleanly separated.

## System Flow
```text
[ React + Vite Frontend ]  --HTTP/JSON (Axios)-->  [ Spring Boot REST API ]  --JDBC/JPA-->  [ PostgreSQL 16 ]
   http://localhost:5173                             http://localhost:8080                    localhost:5432
```

## Components
- **Frontend (`frontend/`)**: Single-page application built with React, Vite, React Router, Axios, and CSS. Handles presentation and API calls.
- **Backend (`backend/`)**: Spring Boot 3.x layered REST API (`controller → service → repository → entity`). Currently exposes only health endpoints (`/api/health` and `/actuator/health`).
- **Database (`database/` & `docker-compose.yml`)**: PostgreSQL 16 running in Docker with a named persistent volume (`admitflow_pgdata`).

## Future Extension Points
Empty folders are already in place for upcoming approved phases:
- Backend: `service/`, `service/impl/`, `repository/`, `entity/`, `dto/`, `exception/`, `security/`
- Frontend: `assets/`, `hooks/`, `context/`, `routes/`, `utils/`, `public/`
- Database: `database/init/`
