# Setup Guide

Step-by-step instructions to run **AdmitFlow** locally.

## Prerequisites
- **Java 17 or 21** (LTS recommended)
- **Maven 3.9+**
- **Node.js 18+** and **npm**
- **Docker Desktop** (with Docker Compose v2+)
- **Git**

## 1. Environment Variables
From the project root, copy `.env.example` to `.env`:

```powershell
# Windows PowerShell
Copy-Item .env.example .env
```

```bash
# macOS / Linux
cp .env.example .env
```

Update `POSTGRES_PASSWORD` and `SPRING_DATASOURCE_PASSWORD` in `.env` with the same local password.

## 2. Start PostgreSQL
Make sure **Docker Desktop** is running, then from the project root:

```bash
docker compose up -d
docker compose ps
```

Wait until `admitflow-postgres` displays **`healthy`**.

## 3. Start the Backend (Spring Boot)
```powershell
# Windows PowerShell (load password into current terminal session if needed)
$env:SPRING_DATASOURCE_PASSWORD = "<your-password-from-.env>"
cd backend
mvn spring-boot:run
```

```bash
# macOS / Linux
export SPRING_DATASOURCE_PASSWORD="<your-password-from-.env>"
cd backend
mvn spring-boot:run
```

Test endpoints:
- `http://localhost:8080/api/health`
- `http://localhost:8080/actuator/health`

Run unit/context test:
```bash
cd backend
mvn test
```

## 4. Start the Frontend (React + Vite)
```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. You should see the **AdmitFlow** welcome page with backend connection status.

## Troubleshooting
- **Docker pipe error:** Open Docker Desktop and wait until it shows "Engine running".
- **Port 5432 already in use:** Stop any local PostgreSQL service or change `POSTGRES_PORT` in `.env`.
- **PowerShell blocks `npm`:** Run `npm.cmd install` / `npm.cmd run dev` instead of `npm`.
- **Backend shows `DOWN` on `/actuator/health`:** Confirm `admitflow-postgres` is healthy and `SPRING_DATASOURCE_PASSWORD` matches `POSTGRES_PASSWORD`.
